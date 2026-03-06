package com.datascenecontainer.publication.interfaces;

import com.datascenecontainer.publication.interfaces.dto.PublishRequest;
import com.datascenecontainer.publication.interfaces.dto.RevokeRequest;
import com.datascenecontainer.publication.application.PublicationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/publications")
@Tag(name = "Publication Management", description = "Public Resource Publication Lifecycle Management")
@RequiredArgsConstructor
public class PublicationController {

    private final PublicationService publicationService;

    @PostMapping
    @Operation(summary = "Publish an Asset")
    public ResponseEntity<String> publish(@RequestBody PublishRequest request) {
        String publicationId = publicationService.publish(request);
        return ResponseEntity.accepted().body(publicationId);
    }

    @PostMapping("/{id}/revoke")
    @Operation(summary = "Revoke a Publication")
    public ResponseEntity<Void> revoke(@PathVariable String id, @RequestBody RevokeRequest request) {
        request.setPublicationId(id);
        publicationService.revoke(request);
        return ResponseEntity.accepted().build();
    }

    @PostMapping("/{id}/success")
    @Operation(summary = "Mark Publication as Success")
    public ResponseEntity<Void> markSuccess(@PathVariable String id) {
        publicationService.markSuccess(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/failure")
    @Operation(summary = "Mark Publication as Failure")
    public ResponseEntity<Void> markFailure(@PathVariable String id, @RequestParam String reason) {
        publicationService.markFailure(id, reason);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/revoked")
    @Operation(summary = "Mark Publication as Revoked")
    public ResponseEntity<Void> markRevoked(@PathVariable String id) {
        publicationService.markRevoked(id);
        return ResponseEntity.ok().build();
    }

    @ExceptionHandler({IllegalArgumentException.class, IllegalStateException.class})
    public ResponseEntity<String> handleBadRequest(RuntimeException ex) {
        return ResponseEntity.badRequest().body(ex.getMessage());
    }
}
