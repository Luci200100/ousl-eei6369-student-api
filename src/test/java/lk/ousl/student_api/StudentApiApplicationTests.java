package lk.ousl.student_api;

import lk.ousl.student_api.controller.StudentController;
import lk.ousl.student_api.model.Student;
import lk.ousl.student_api.repository.StudentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class StudentApiApplicationTests {

	private StudentRepository studentRepository;
	private MockMvc mockMvc;

	@BeforeEach
	void setUp() {
		studentRepository = Mockito.mock(StudentRepository.class);
		StudentController controller = new StudentController(studentRepository);
		mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
	}

	@Test
	void shouldReturnAllStudents() throws Exception {
		Student s = new Student("S22014589", "Kasun Perera", "[email protected]", "EEI6369 Cloud Computing");
		s.setId(1L);
		when(studentRepository.findAll()).thenReturn(List.of(s));

		mockMvc.perform(get("/api/students"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].registrationNo").value("S22014589"))
				.andExpect(jsonPath("$[0].fullName").value("Kasun Perera"));
	}

	@Test
	void shouldCreateNewStudent() throws Exception {
		Student saved = new Student("S22099881", "Nimali Silva", "[email protected]", "EEI6369 Cloud Computing");
		saved.setId(2L);
		when(studentRepository.save(any(Student.class))).thenReturn(saved);

		String payload = """
                {
                  "registrationNo": "S22099881",
                  "fullName": "Nimali Silva",
                  "email": "[email protected]",
                  "course": "EEI6369 Cloud Computing"
                }
                """;

		mockMvc.perform(post("/api/students")
						.contentType(MediaType.APPLICATION_JSON)
						.content(payload))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.id").value(2))
				.andExpect(jsonPath("$.registrationNo").value("S22099881"));
	}

	@Test
	void shouldGetUpdateAndDeleteStudentById() throws Exception {
		Student existing = new Student("S22014589", "Kasun Perera", "[email protected]", "Cloud Computing");
		existing.setId(1L);
		when(studentRepository.findById(1L)).thenReturn(Optional.of(existing));
		when(studentRepository.save(any(Student.class))).thenAnswer(inv -> inv.getArgument(0));
		when(studentRepository.existsById(1L)).thenReturn(true);

		mockMvc.perform(get("/api/students/1"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.email").value("[email protected]"));

		String updatePayload = """
                {
                  "registrationNo": "S22014589",
                  "fullName": "Kasun G. Perera",
                  "email": "[email protected]",
                  "course": "EEI6369 Cloud & DevSecOps"
                }
                """;

		mockMvc.perform(put("/api/students/1")
						.contentType(MediaType.APPLICATION_JSON)
						.content(updatePayload))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.fullName").value("Kasun G. Perera"));

		mockMvc.perform(delete("/api/students/1"))
				.andExpect(status().isNoContent());

		mockMvc.perform(get("/api/students/999"))
				.andExpect(status().isNotFound());

		mockMvc.perform(put("/api/students/999")
						.contentType(MediaType.APPLICATION_JSON)
						.content(updatePayload))
				.andExpect(status().isNotFound());

		mockMvc.perform(delete("/api/students/999"))
				.andExpect(status().isNotFound());
	}
}
