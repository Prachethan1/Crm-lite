package com.crm_backend.crm.lead;

import com.crm_backend.crm.note.NoteDtos;
import jakarta.validation.Valid;
import org.springframework.data.domain.*;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/leads")
public class LeadController {
    private final LeadService service;
    public LeadController(LeadService s){ this.service = s; }

    @GetMapping
    public Page<LeadService.LeadResponse> list(
            @RequestParam(required=false) LeadStatus status,
            @RequestParam(defaultValue="false") boolean dueToday,
            @RequestParam(defaultValue="0") int page,
            @RequestParam(defaultValue="20") int size
    ) {
        return service.list(status, dueToday, PageRequest.of(page, size, Sort.by("updatedAt").descending()));
    }

    @PostMapping public LeadService.LeadResponse create(@Valid @RequestBody LeadService.LeadRequest req){
        return service.create(req);
    }

    @GetMapping("/{id}") public LeadService.LeadResponse get(@PathVariable Long id){ return service.get(id); }

    @PutMapping("/{id}") public LeadService.LeadResponse update(@PathVariable Long id, @Valid @RequestBody LeadService.LeadRequest req){
        return service.update(id, req);
    }

    @DeleteMapping("/{id}") public void delete(@PathVariable Long id){ service.delete(id); }

    @GetMapping("/{id}/notes") public java.util.List<NoteDtos.NoteResponse> notes(@PathVariable Long id){
        return service.notes(id);
    }

    @PostMapping("/{id}/notes") public NoteDtos.NoteResponse add(@PathVariable Long id, @RequestBody NoteDtos.CreateNoteRequest req){
        return service.addNote(id, req);
    }
}

