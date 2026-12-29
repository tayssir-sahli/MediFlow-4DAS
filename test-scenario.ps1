# MediFlow - test automatique du scenario complet
# Lancer depuis la racine du projet, avec docker compose demarre :
#   powershell -ExecutionPolicy Bypass -File .\test-scenario.ps1
# Le script utilise les id renvoyes par chaque service : il marche aussi sur une base non vide.

$ErrorActionPreference = 'Continue'
[Console]::OutputEncoding = [Text.Encoding]::UTF8
$global:ok = 0; $global:ko = 0
$s = Get-Date -Format 'HHmmss'
$demain = (Get-Date).AddDays(1).ToString('yyyy-MM-dd')
$jourRdv = (Get-Date).AddDays(2).ToString('yyyy-MM-dd')

$urlU = 'http://localhost:8081'; $urlD = 'http://localhost:8083'; $urlR = 'http://localhost:8086'
$urlP = 'http://localhost:8085'; $urlO = 'http://localhost:8092'; $urlB = 'http://localhost:8082'
$urlN = 'http://localhost:8087/notifications_service'

function Call($method, $url, $body) {
    $p = @{ Method = $method; Uri = $url; UseBasicParsing = $true; ContentType = 'application/json; charset=utf-8' }
    if ($body) { $p.Body = [Text.Encoding]::UTF8.GetBytes(($body | ConvertTo-Json -Depth 6 -Compress)) }
    try {
        $r = Invoke-WebRequest @p
        $txt = [Text.Encoding]::UTF8.GetString($r.RawContentStream.ToArray())   # accents corrects
        $obj = $null; if ($txt) { try { $obj = $txt | ConvertFrom-Json } catch {} }
        return @{ code = [int]$r.StatusCode; data = $obj; raw = $txt }
    } catch {
        $code = 0; $raw = $_.Exception.Message
        if ($_.Exception.Response) {
            $code = [int]$_.Exception.Response.StatusCode
            try { $raw = (New-Object IO.StreamReader($_.Exception.Response.GetResponseStream())).ReadToEnd() } catch {}
        }
        return @{ code = $code; data = $null; raw = $raw }
    }
}

function Check($etape, $res, [int[]]$attendus) {
    if ($attendus -contains $res.code) {
        $global:ok++; Write-Host ("[OK]     {0}  -> {1}" -f $etape, $res.code) -ForegroundColor Green
    } else {
        $global:ko++; Write-Host ("[ERREUR] {0}  -> {1} (attendu {2})" -f $etape, $res.code, ($attendus -join '/')) -ForegroundColor Red
        $txt = $res.raw; if ($txt.Length -gt 300) { $txt = $txt.Substring(0, 300) }
        Write-Host "         $txt" -ForegroundColor DarkYellow
    }
}

function Verif($etape, [bool]$condition, $detail) {
    if ($condition) { $global:ok++; Write-Host "[OK]     $etape" -ForegroundColor Green }
    else { $global:ko++; Write-Host "[ERREUR] $etape  ($detail)" -ForegroundColor Red }
}

function Liste($data) {
    if ($null -eq $data) { return @() }
    if ($data -is [array]) { return $data }
    if ($data.PSObject.Properties.Name -contains 'content') { return @($data.content) }
    return @($data)
}

Write-Host "`n=== Attente que tous les services soient prets (max 5 min) ===" -ForegroundColor Cyan
$urls = @('http://localhost:8180/realms/mediflow', "$urlU/v3/api-docs", "$urlD/v3/api-docs", "$urlR/v3/api-docs", "$urlP/v3/api-docs", "$urlO/v3/api-docs", "$urlB/v3/api-docs", 'http://localhost:8087/v3/api-docs')
$fin = (Get-Date).AddMinutes(5)
foreach ($url in $urls) {
    while ($true) {
        try { $null = Invoke-WebRequest -Uri $url -UseBasicParsing -TimeoutSec 5; Write-Host "  pret : $url" -ForegroundColor Green; break }
        catch { if ((Get-Date) -gt $fin) { Write-Host "  PAS PRET apres 5 min : $url" -ForegroundColor Red; break }; Write-Host "  en attente : $url" -ForegroundColor DarkGray; Start-Sleep -Seconds 5 }
    }
}
Write-Host "  verification d'Eureka (8 services inscrits) ..." -ForegroundColor DarkGray
while ((Get-Date) -lt $fin) {
    try {
        $apps = (Invoke-RestMethod -Uri 'http://localhost:8761/eureka/apps' -Headers @{ Accept = 'application/json' } -UseBasicParsing).applications.application
        $nb = @($apps).Count
        if ($nb -ge 8) { Write-Host "  pret : Eureka ($nb services)" -ForegroundColor Green; break }
        Write-Host "  en attente : Eureka ($nb/8 services)" -ForegroundColor DarkGray
    } catch { Write-Host "  en attente : Eureka" -ForegroundColor DarkGray }
    Start-Sleep -Seconds 5
}
Write-Host "  30 secondes pour que chaque service connaisse les autres (cache Eureka) ..." -ForegroundColor DarkGray
Start-Sleep -Seconds 30

Write-Host "`n=== Etape 1 - Utilisateurs ===" -ForegroundColor Cyan
$r = Call POST "$urlU/users/register" @{ username = "sami$s"; email = "sami$s@mediflow.tn"; password = 'motdepasse1'; nom = 'Ben Ali'; prenom = 'Sami'; telephone = '20123456'; role = 'PATIENT'; dateNaissance = '1998-04-12' }
Check '1.1 Creer le patient' $r 200,201; $patient = $r.data.id
# Medecin et pharmacien : reserves a l'ADMIN (POST /users avec un jeton ADMIN)
$admin = $null
try {
    $admin = (Invoke-RestMethod -Method POST -Uri 'http://localhost:8180/realms/mediflow/protocol/openid-connect/token' -UseBasicParsing `
        -Body @{ grant_type = 'password'; client_id = 'mediflow-frontend'; username = 'admin-mediflow'; password = 'admin123' }).access_token
    Verif '1.2 Jeton ADMIN obtenu (admin-mediflow)' ([bool]$admin) 'pas de jeton'
} catch { Verif '1.2 Jeton ADMIN obtenu (admin-mediflow)' $false "$($_.Exception.Message) - Keycloak a-t-il ete recree ? (docker compose down -v puis up -d)" }
Check '1.2 Medecin via /register refuse (reserve aux patients)' (Call POST "$urlU/users/register" @{ username = "x$s"; email = "x$s@mediflow.tn"; password = 'motdepasse1'; nom = 'X'; prenom = 'X'; role = 'MEDECIN' }) 403
function CallAdmin($body) {
    try {
        $r = Invoke-WebRequest -Method POST -Uri "$urlU/users" -UseBasicParsing -Headers @{ Authorization = "Bearer $admin" } `
            -ContentType 'application/json; charset=utf-8' -Body ([Text.Encoding]::UTF8.GetBytes(($body | ConvertTo-Json -Compress)))
        return @{ code = [int]$r.StatusCode; data = ($r.Content | ConvertFrom-Json); raw = $r.Content }
    } catch {
        $code = 0; $raw = $_.Exception.Message
        if ($_.Exception.Response) { $code = [int]$_.Exception.Response.StatusCode; try { $raw = (New-Object IO.StreamReader($_.Exception.Response.GetResponseStream())).ReadToEnd() } catch {} }
        return @{ code = $code; data = $null; raw = $raw }
    }
}
$r = CallAdmin @{ username = "karim$s"; email = "karim$s@mediflow.tn"; password = 'motdepasse1'; nom = 'Trabelsi'; prenom = 'Karim'; role = 'MEDECIN'; specialite = 'Generaliste' }
Check '1.3 Creer le medecin (ADMIN, POST /users)' $r 201; $medecin = $r.data.id
$r = CallAdmin @{ username = "leila$s"; email = "leila$s@mediflow.tn"; password = 'motdepasse1'; nom = 'Gharbi'; prenom = 'Leila'; role = 'PHARMACIEN' }
Check '1.4 Creer le pharmacien (ADMIN, POST /users)' $r 201; $pharmacien = $r.data.id
Write-Host "         patient=$patient  medecin=$medecin  pharmacien=$pharmacien"
if (-not $patient -or -not $medecin -or -not $pharmacien) { Write-Host "Arret : les utilisateurs n'ont pas ete crees (Keycloak demarre ?)." -ForegroundColor Red; exit 1 }

foreach ($u in @(@($patient, 'PATIENT', "sami$s@mediflow.tn"), @($medecin, 'MEDECIN', "karim$s@mediflow.tn"), @($pharmacien, 'PHARMACIEN', "leila$s@mediflow.tn"))) {
    $r = Call POST "$urlN/destinataires/$($u[0])/synchroniser" $null
    if ($r.code -eq 200) { Check "1.5 Synchroniser le destinataire $($u[0]) (Feign)" $r 200 }
    else {
        Write-Host "         synchronisation $($u[0]) -> $($r.code), on passe par PUT" -ForegroundColor DarkYellow
        $r = Call PUT "$urlN/destinataires/$($u[0])" @{ email = $u[2]; nom = "Test $($u[1])"; role = $u[1] }
        Check "1.5 Enregistrer le destinataire $($u[0]) (PUT)" $r 200,201
    }
}

Write-Host "`n=== Etape 1.6 - Securite : jeton Keycloak (JWT) ===" -ForegroundColor Cyan
$jeton = $null
try {
    $tok = Invoke-RestMethod -Method POST -Uri 'http://localhost:8180/realms/mediflow/protocol/openid-connect/token' -UseBasicParsing `
        -ContentType 'application/x-www-form-urlencoded' `
        -Body @{ grant_type = 'password'; client_id = 'mediflow-frontend'; username = "sami$s"; password = 'motdepasse1' }
    $jeton = $tok.access_token
    Verif '1.6 Obtenir un jeton Keycloak pour le patient' ([bool]$jeton) 'pas de access_token'
} catch { Verif '1.6 Obtenir un jeton Keycloak pour le patient' $false $_.Exception.Message }
Check '1.6 GET /users/me SANS jeton refuse' (Call GET "$urlU/users/me" $null) 401
if ($jeton) {
    try {
        $me = Invoke-RestMethod -Uri "$urlU/users/me" -Headers @{ Authorization = "Bearer $jeton" } -UseBasicParsing
        Verif "1.6 GET /users/me AVEC jeton accepte (connecte : $($me.username), role $($me.role))" ($me.username -eq "sami$s") $me.username
    } catch { Verif '1.6 GET /users/me AVEC jeton accepte' $false $_.Exception.Message }
}

Write-Host "`n=== Etape 2 - Dossier Medical ===" -ForegroundColor Cyan
Check '2.1 Creer le dossier' (Call POST "$urlD/dossiers" @{ patientId = $patient; groupeSanguin = 'O+' }) 200,201
Check '2.1 Doublon refuse' (Call POST "$urlD/dossiers" @{ patientId = $patient; groupeSanguin = 'O+' }) 409
Check '2.2 Modifier le groupe sanguin' (Call PATCH "$urlD/dossiers/$patient/groupe-sanguin" @{ groupeSanguin = 'A-' }) 200
Check '2.3 Ajouter l allergie' (Call POST "$urlD/dossiers/$patient/allergies" @{ substance = 'Penicilline'; gravite = 'GRAVE' }) 200,201

Write-Host "`n=== Etape 3 - Rendez-vous ===" -ForegroundColor Cyan
$r = Call POST "$urlR/rendez-vous/disponibilites/medecins/$medecin" @{ date = $jourRdv; heureDebut = '10:00'; heureFin = '10:30' }
Check '3.1 Publier un creneau' $r 200,201; $dispo = $r.data.id
$r = Call POST "$urlR/rendez-vous" @{ patientId = $patient; medecinId = $medecin; disponibiliteId = $dispo; motif = 'Douleurs a l estomac' }
Check '3.2 Reserver (Feign vers Utilisateurs, publie rdv.cree)' $r 201; $rdv = $r.data.id
Check '3.3 Confirmer' (Call PATCH "$urlR/rendez-vous/$rdv/confirmer" $null) 200
Check '3.4 Terminer (publie consultation.terminee)' (Call PATCH "$urlR/rendez-vous/$rdv/terminer" @{ diagnostic = 'Gastrite'; compteRendu = 'Traitement de 7 jours.' }) 200
Check '3.x Terminer deux fois refuse' (Call PATCH "$urlR/rendez-vous/$rdv/terminer" @{ diagnostic = 'Gastrite' }) 409

Write-Host "`n=== Etape 4 - Pharmacie : catalogue et stock ===" -ForegroundColor Cyan
$r = Call POST "$urlP/pharmacie/medicaments" @{ nom = "Doliprane 500 $s"; dosage = '500 mg'; forme = 'COMPRIME'; description = 'Paracetamol' }
Check '4.1 Ajouter Doliprane' $r 200,201; $doli = $r.data.id
$r = Call POST "$urlP/pharmacie/medicaments" @{ nom = "Penicilline G $s"; dosage = '1 MUI'; forme = 'INJECTABLE'; description = 'Antibiotique' }
Check '4.1 Ajouter Penicilline G' $r 200,201; $peni = $r.data.id
Check '4.2 Mettre 12 en stock' (Call PUT "$urlP/pharmacie/1/stock/$doli" @{ quantite = 12; seuilAlerte = 10; pharmacienId = $pharmacien }) 200,201

Write-Host "`n=== Etape 5 - Ordonnances puis delivrance ===" -ForegroundColor Cyan
$r = Call POST "$urlO/ordonnances" @{ patientId = $patient; medecinId = $medecin; dateExpiration = (Get-Date).AddDays(30).ToString('yyyy-MM-dd'); lignes = @(@{ medicamentId = $doli; quantite = 3; posologie = '1 comprime 3 fois par jour'; duree = 7 }) }
Check '5.1 Creer l ordonnance (Feign Pharmacie + Dossier)' $r 200,201; $ord = $r.data.idOrdonnance
$r = Call PATCH "$urlO/ordonnances/$ord/statut?statut=EMISE" $null
Check '5.2 Emettre (publie ordonnance.emise)' $r 200; $code = $r.data.code
Write-Host "         code ordonnance = $code"
Check '5.3 Allergie refusee' (Call POST "$urlO/ordonnances" @{ patientId = $patient; medecinId = $medecin; lignes = @(@{ medicamentId = $peni; quantite = 1; posologie = '1 injection'; duree = 1 }) }) 409
$r = Call POST "$urlP/pharmacie/delivrances" @{ pharmacieId = 1; ordonnanceCode = $code; pharmacienId = $pharmacien }
if ($r.code -eq 503) { Write-Host "         503 au premier appel (demarrage), nouvel essai dans 10 s" -ForegroundColor DarkYellow; Start-Sleep -Seconds 10; $r = Call POST "$urlP/pharmacie/delivrances" @{ pharmacieId = 1; ordonnanceCode = $code; pharmacienId = $pharmacien } }
Check '5.4 Delivrer (publie medicament.delivre + stock.faible)' $r 200,201
Check '5.5 Deuxieme delivrance refusee' (Call POST "$urlP/pharmacie/delivrances" @{ pharmacieId = 1; ordonnanceCode = $code; pharmacienId = $pharmacien }) 409

Write-Host "`n=== Etape 6 - Facturation ===" -ForegroundColor Cyan
$r = Call POST "$urlB/billing-service/invoices?appointmentId=$rdv&amount=60" $null
Check '6.1 Creer la facture (Feign Rendez-vous, publie facture.creee)' $r 201; $fac = $r.data.id
Check '6.2 Payer (publie paiement.confirme)' (Call POST "$urlB/billing-service/invoices/$fac/payments?method=CARTE" $null) 200
Check '6.x Payer deux fois refuse' (Call POST "$urlB/billing-service/invoices/$fac/payments?method=CARTE" $null) 409

Write-Host "`n... 8 secondes pour laisser Kafka livrer les evenements ..." -ForegroundColor Gray
Start-Sleep -Seconds 8

Write-Host "`n=== Verification asynchrone cote Dossier ===" -ForegroundColor Cyan
$r = Call GET "$urlD/dossiers/$patient/consultations" $null
for ($i = 0; $i -lt 6 -and @(Liste $r.data).Count -lt 1; $i++) { Start-Sleep -Seconds 5; $r = Call GET "$urlD/dossiers/$patient/consultations" $null }
Write-Host "         consultations : $($r.raw)"
Verif '3.5 Consultation ajoutee au dossier par Kafka' (@(Liste $r.data).Count -ge 1) "code $($r.code)"

Write-Host "`n=== Etape 7 - Notifications & Dashboard ===" -ForegroundColor Cyan
$titres = (Liste (Call GET "$urlN/notifications?userId=$patient" $null).data | ForEach-Object { $_.titre }) -join ' | '
Write-Host "         patient : $titres"
foreach ($t in 'Rendez-vous confirm', 'Compte rendu', 'Nouvelle ordonnance', 'dicaments d', 'Nouvelle facture', 'Paiement confirm') {
    Verif "7.1 Patient a recu '$t'" ($titres -like "*$t*") 'notification absente'
}
$tm = (Liste (Call GET "$urlN/notifications?userId=$medecin" $null).data | ForEach-Object { $_.titre }) -join ' | '
Verif "7.1 Medecin a recu 'Nouveau rendez-vous'" ($tm -like '*Nouveau rendez-vous*') $tm
$tp = (Liste (Call GET "$urlN/notifications?userId=$pharmacien" $null).data | ForEach-Object { $_.titre }) -join ' | '
Verif "7.1 Pharmacien a recu 'Stock faible'" ($tp -like '*Stock faible*') $tp

$r = Call GET "$urlN/notifications/stats/admin" $null
Check '7.3 Statistiques admin' $r 200
Write-Host "         $($r.raw)"
Check '7.4 Envoyer les rappels de la veille' (Call POST "$urlN/rappels/envoi?date=$demain" $null) 200,202,204
$titres2 = (Liste (Call GET "$urlN/notifications?userId=$patient" $null).data | ForEach-Object { $_.titre }) -join ' | '
Verif '7.4 Patient a recu le rappel' ($titres2 -like '*Rappel*') 'rappel absent'
Check '7.5 Evenements deja traites (anti-doublon)' (Call GET "$urlN/evenements-traites" $null) 200

try {
    $mails = Invoke-RestMethod -Uri 'http://localhost:8025/api/v2/messages?limit=1' -UseBasicParsing
    Verif "7.2 Emails dans MailHog (total : $($mails.total))" ($mails.total -ge 1) 'aucun email'
} catch { Verif '7.2 MailHog joignable' $false $_.Exception.Message }

Write-Host "`n=== Jeton pour Swagger (Authorize) ===" -ForegroundColor Cyan
try {
    (Invoke-RestMethod -Method POST -Uri http://localhost:8180/realms/mediflow/protocol/openid-connect/token -UseBasicParsing -Body @{grant_type='password';client_id='mediflow-frontend';username="sami$s";password='motdepasse1'}).access_token | Set-Clipboard
    Write-Host "Jeton du patient sami$s copie dans le presse-papiers : Swagger > Authorize > Ctrl+V dans Value." -ForegroundColor Green
    Write-Host "Pour un nouveau jeton plus tard (il expire vite) :" -ForegroundColor Gray
    Write-Host "(Invoke-RestMethod -Method POST -Uri http://localhost:8180/realms/mediflow/protocol/openid-connect/token -Body @{grant_type='password';client_id='mediflow-frontend';username='sami$s';password='motdepasse1'}).access_token | Set-Clipboard" -ForegroundColor Gray
} catch { Write-Host "Impossible d'obtenir le jeton : $($_.Exception.Message)" -ForegroundColor Red }

Write-Host "`n=== RESULTAT : $global:ok OK, $global:ko ERREUR(S) ===" -ForegroundColor $(if ($global:ko -eq 0) { 'Green' } else { 'Red' })
