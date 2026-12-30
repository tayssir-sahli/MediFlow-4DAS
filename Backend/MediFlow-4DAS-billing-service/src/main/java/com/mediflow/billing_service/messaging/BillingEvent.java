package com.mediflow.billing_service.messaging;

public record BillingEvent(String topic, FactureEvent payload) {}