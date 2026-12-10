package dev.ryanbelan.portfolio.projects.api;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import dev.ryanbelan.portfolio.projects.domain.Project;
import dev.ryanbelan.portfolio.projects.domain.ProjectDetail;
import dev.ryanbelan.portfolio.projects.manager.ProjectManager;

/** Internal API, called by the gateway only. Thin: every decision is in {@link ProjectManager}. */
@RestController
@RequestMapping("/projects")
public class ProjectController {

    /** GitHub's own rule for repo names. */
    private static final String NAME = "{name:[A-Za-z0-9._-]{1,100}}";

    private final ProjectManager projects;

    public ProjectController(ProjectManager projects) {
        this.projects = projects;
    }

    /** TODO(you): every project, as JSON. */
    @GetMapping
    public List<Project> list() {
        throw new UnsupportedOperationException("TODO: list");
    }

    /** TODO(you): one project, or 404 via {@link #notFound} (Spring turns it into problem+json). */
    @GetMapping("/" + NAME)
    public ProjectDetail get(@PathVariable String name) {
        throw new UnsupportedOperationException("TODO: get");
    }

    /** TODO(you): 204 No Content when it is a project, 404 otherwise. */
    @PostMapping("/" + NAME + "/refresh")
    public ResponseEntity<Void> refresh(@PathVariable String name) {
        throw new UnsupportedOperationException("TODO: refresh");
    }

    /** Helper: the 404 for an unknown project. */
    static ResponseStatusException notFound(String name) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "No portfolio project named " + name);
    }
}
