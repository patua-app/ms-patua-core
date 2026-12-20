package com.patua.core.shared.events;

public final class KafkaTopics {

    public static final String NEGOTIATION_MATCH_CREATED = "negotiation.match.created";
    public static final String NEGOTIATION_MESSAGE_SENT = "negotiation.message.sent";
    public static final String NEGOTIATION_PROPOSAL_UPDATED = "negotiation.proposal.updated";
    public static final String DOCUMENT_UPLOADED = "document.uploaded";
    public static final String DOCUMENT_VALIDATED = "document.validated";
    public static final String DOCUMENT_EXPIRING = "document.expiring";
    public static final String VACCINE_REMINDER_SCHEDULED = "vaccine.reminder.scheduled";
    public static final String MODERATION_REPORT_CREATED = "moderation.report.created";
    public static final String MODERATION_TRIAGE_COMPLETED = "moderation.triage.completed";
    public static final String AUDIT_ACTION_RECORDED = "audit.action.recorded";

    private KafkaTopics() {
    }
}
