package ru.andrewkir.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.andrewkir.api.CatalogDtos.AssignmentInput;
import ru.andrewkir.api.CatalogDtos.AssignmentView;
import ru.andrewkir.entity.Assignment;
import ru.andrewkir.repository.AssignmentRepository;
import ru.andrewkir.repository.LessonRepository;
import ru.andrewkir.repository.SubmissionRepository;

@Service
public class AssignmentService extends CrudService<Assignment, AssignmentInput, AssignmentView> {
    private final AssignmentRepository assignments;
    private final LessonRepository lessonRepository;
    private final SubmissionRepository submissionRepository;

    public AssignmentService(AssignmentRepository assignmentRepository,
            LessonRepository lessonRepository,
            SubmissionRepository submissionRepository) {
        super(assignmentRepository, "Assignment");
        this.assignments = assignmentRepository;
        this.lessonRepository = lessonRepository;
        this.submissionRepository = submissionRepository;
    }

    @Override
    @Transactional
    public AssignmentView update(Long id, AssignmentInput input) {
        Assignment assignment = requireForUpdate(assignments, id);
        apply(assignment, input);
        return view(assignment);
    }

    // Grading and changes to the maximum score must share the same row lock.
    static Assignment requireForUpdate(AssignmentRepository assignments, Long id) {
        return assignments.findForUpdate(id).orElseThrow(() -> ApiException.missing("Assignment", id));
    }

    @Override
    protected Assignment newEntity() {
        return new Assignment();
    }

    @Override
    protected void apply(Assignment entity, AssignmentInput input) {
        Lookup.sameParent(entity.getId() == null ? null : entity.getLesson().getId(),
                input.lessonId(), "lesson");
        entity.setLesson(Lookup.require(lessonRepository, input.lessonId(), "Lesson"));
        entity.setTitle(input.title());
        entity.setDescription(input.description());
        entity.setDueAt(input.dueAt());
        if (entity.getId() != null &&
                submissionRepository.existsByAssignmentIdAndScoreGreaterThan(entity.getId(), input.maxScore())) {
            throw ApiException.conflict("Maximum score cannot be lower than an existing grade");
        }
        entity.setMaxScore(input.maxScore());
    }

    @Override
    protected AssignmentView view(Assignment entity) {
        return new AssignmentView(entity.getId(), entity.getLesson().getId(),
                entity.getTitle(),
                entity.getDescription(),
                entity.getDueAt(),
                entity.getMaxScore());
    }
}
