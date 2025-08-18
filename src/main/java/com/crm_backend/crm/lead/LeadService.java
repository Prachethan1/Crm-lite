package com.crm_backend.crm.lead;

import com.crm_backend.crm.note.Note;
import com.crm_backend.crm.note.NoteDtos;
import com.crm_backend.crm.note.NoteRepository;
import com.crm_backend.crm.security.CurrentUser;
import com.crm_backend.crm.user.User;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.constraints.*;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.List;

@Service
public class LeadService {
    private final LeadRepository leads; private final NoteRepository notes;
    public LeadService(LeadRepository l, NoteRepository n){ leads=l; notes=n; }

    public record LeadRequest(
            @NotBlank String name, String company, String email, String phone,
            LeadStatus status, LocalDate nextFollowUp) {}

    public record LeadResponse(
            Long id, String name, String company, String email, String phone,
            LeadStatus status, LocalDate nextFollowUp,
            String badge, // "Today" | "Overdue" | ""
            String createdByEmail
    ){}

    private String computeBadge(Lead lead) {
        if (lead.getNextFollowUp()==null) return "";
        var today = LocalDate.now(ZoneId.of("Asia/Kolkata"));
        if ((lead.getStatus()!=LeadStatus.WON && lead.getStatus()!=LeadStatus.LOST)
                && lead.getNextFollowUp().isBefore(today)) return "Overdue";
        if (lead.getNextFollowUp().isEqual(today)) return "Today";
        return "";
    }

    private LeadResponse toDto(Lead l){
        return new LeadResponse(
                l.getId(), l.getName(), l.getCompany(), l.getEmail(), l.getPhone(),
                l.getStatus(), l.getNextFollowUp(), computeBadge(l),
                l.getCreatedBy()!=null ? l.getCreatedBy().getEmail() : null
        );
    }

    public Page<LeadResponse> list(LeadStatus status, boolean dueToday, Pageable pageable){
//        Page<Lead> page = (status!=null) ? leads.findByStatus(status, pageable) : leads.findAll(pageable);
//        var today = LocalDate.now(ZoneOffset.UTC);
//        var mapped = page.map(this::toDto);
//        if (dueToday) {
//            mapped = mapped.map(l-> l).filter(l -> "Today".equals(l.badge()));
//        }
//        return new PageImpl<>(mapped.getContent(), pageable, mapped.getTotalElements());

        Page<Lead> page = (status != null)
                ? leads.findByStatus(status, pageable)
                : leads.findAll(pageable);

        var today = LocalDate.now(ZoneOffset.UTC);

        List<LeadResponse> filtered = page
                .map(this::toDto)
                .stream()
                .filter(l -> !dueToday || "Today".equals(l.badge()))
                .toList();

        return new PageImpl<>(filtered, pageable, filtered.size());
    }

    public LeadResponse create(LeadRequest req){
        User me = CurrentUser.get();
        Lead l = new Lead();
        l.setName(req.name());
        l.setCompany(req.company());
        l.setEmail(req.email());
        l.setPhone(req.phone());
//        if (req.status()!=null) l.setStatus(req.status()); // default NEW
        l.setStatus(req.status() != null ? req.status() : LeadStatus.NEW);
        l.setNextFollowUp(req.nextFollowUp());
        l.setCreatedBy(me);
        l = leads.save(l);
        return toDto(l);
    }

    public LeadResponse update(Long id, LeadRequest req){
        Lead l = leads.findById(id).orElseThrow(()->new EntityNotFoundException("Lead not found"));
        l.setName(req.name());
        l.setCompany(req.company());
        l.setEmail(req.email());
        l.setPhone(req.phone());
        if (req.status()!=null) l.setStatus(req.status());
        l.setNextFollowUp(req.nextFollowUp());
        l = leads.save(l);
        return toDto(l);
    }

    public void delete(Long id){ leads.deleteById(id); }

    public LeadResponse get(Long id){
        return toDto(leads.findById(id).orElseThrow(()->new EntityNotFoundException("Lead not found")));
    }

    public List<NoteDtos.NoteResponse> notes(Long leadId){
        Lead lead = leads.findById(leadId).orElseThrow();
        return notes.findByLeadOrderByCreatedAtAsc(lead).stream().map(n->
                new NoteDtos.NoteResponse(n.getId(), n.getAuthor().getId(), n.getLead().getId(), n.getBody(), n.getCreatedAt())
        ).toList();
    }

    public NoteDtos.NoteResponse addNote(Long leadId, NoteDtos.CreateNoteRequest req){
        Lead lead = leads.findById(leadId).orElseThrow(()->new EntityNotFoundException("Lead not found"));
        User me = CurrentUser.get();
        Note n = new Note();
        n.setLead(lead); n.setAuthor(me); n.setBody(req.body());
        n = notes.save(n);
        return new NoteDtos.NoteResponse(n.getId(), me.getId(), n.getLead().getId(), n.getBody(), n.getCreatedAt());
    }
}

