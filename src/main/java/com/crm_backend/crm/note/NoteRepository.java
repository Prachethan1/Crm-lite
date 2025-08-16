package com.crm_backend.crm.note;

import com.crm_backend.crm.lead.Lead;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface NoteRepository extends JpaRepository<Note, Long> {
    List<Note> findByLeadOrderByCreatedAtAsc(Lead lead);
}

