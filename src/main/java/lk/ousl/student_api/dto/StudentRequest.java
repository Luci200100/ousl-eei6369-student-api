package lk.ousl.student_api.dto;

public record StudentRequest(
        String registrationNo,
        String fullName,
        String email,
        String course
) {
}