package com.crm_backend.crm.note;

import java.time.Instant;

public class NoteDtos {
    public record CreateNoteRequest(String body) {}
    public record NoteResponse(Long id, Long authorId, Long leadId, String body, Instant createdAt) {}
}

