package ru.andrewkir.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.andrewkir.api.LearningDtos.ReviewInput;
import ru.andrewkir.api.LearningDtos.ReviewView;
import ru.andrewkir.entity.CourseReview;
import ru.andrewkir.repository.CourseRepository;
import ru.andrewkir.repository.CourseReviewRepository;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReviewService {
    private final CourseRepository courses;
    private final CourseReviewRepository reviews;
    private final EnrollmentService enrollments;

    @Transactional
    public ReviewView create(Long courseId, ReviewInput input) {
        var course = Lookup.require(courses, courseId, "Course");
        var student = enrollments.requireEnrolledStudent(courseId, input.studentId());
        if (reviews.existsByCourseIdAndStudentId(courseId, student.getId())) {
            throw ApiException.conflict("The student has already reviewed this course");
        }

        var review = new CourseReview();
        review.setCourse(course);
        review.setStudent(student);
        review.setCreatedAt(Instant.now());
        apply(review, input);
        return view(reviews.save(review));
    }

    public List<ReviewView> list(Long courseId) {
        Lookup.require(courses, courseId, "Course");
        return reviews.findAllByCourseIdOrderById(courseId).stream().map(this::view).toList();
    }

    public ReviewView get(Long id) {
        return view(find(id));
    }

    @Transactional
    public ReviewView update(Long id, ReviewInput input) {
        var review = find(id);
        if (!review.getStudent().getId().equals(input.studentId())) {
            throw ApiException.forbidden("Only the review author may edit this review");
        }
        apply(review, input);
        return view(review);
    }

    @Transactional
    public void delete(Long id) {
        reviews.delete(find(id));
    }

    private CourseReview find(Long id) {
        return Lookup.require(reviews, id, "CourseReview");
    }

    private void apply(CourseReview review, ReviewInput input) {
        review.setRating(input.rating());
        review.setComment(input.comment());
    }

    private ReviewView view(CourseReview review) {
        return new ReviewView(review.getId(), review.getCourse().getId(), review.getStudent().getId(),
                review.getRating(), review.getComment(), review.getCreatedAt());
    }
}
