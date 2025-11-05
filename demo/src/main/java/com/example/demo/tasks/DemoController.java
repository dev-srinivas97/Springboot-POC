package com.example.demo.tasks;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.Pojo.TaskStatus;
import com.example.demo.Pojo.TasksPojo;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

@RestController
@RequestMapping("/tasks")
public class DemoController {

	private static final String FILE_PATH = "src/main/resources/static/TaskList.json";
	private static final ObjectMapper mapper = new ObjectMapper();

	private static List<TasksPojo> tasks;

	public DemoController() {
		try {
			tasks = mapper.readValue(new File(FILE_PATH), new TypeReference<List<TasksPojo>>() {
			});
		} catch (Exception e) {
			System.out.println("Exception occurred while reading data from file");
		}
	}

	@GetMapping
	private ResponseEntity<?> getTasks() {
		String content = null;
		try {
			content = Files.readString(Path.of(FILE_PATH));
			System.out.println(content);
		} catch (Exception e) {

			return ResponseEntity.status(HttpStatus.BAD_REQUEST).contentType(MediaType.APPLICATION_JSON).body(null);
		}

		return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(content);
	}

	@GetMapping("/{id}")
	public ResponseEntity<?> getTasksById(@PathVariable("id") int taskId) {
		try {

			TasksPojo task = tasks.stream().filter(t -> t.getId() == taskId).findFirst().orElse(null);

			if (task == null) {
				throw new NullPointerException("invalid id, please provide valid ID.");
			}

			System.out.println("id" + task.getDescription());

			return ResponseEntity.status(HttpStatus.OK).body(task);
		} catch (NullPointerException ex) {

			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Error reading task: " + ex.getMessage());
		} catch (Exception e) {
			e.printStackTrace();
			return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body("Error reading task: " + e.getMessage());
		}
	}

	@PutMapping("/{id}")
	public ResponseEntity<?> updateTasks(@RequestBody TasksPojo updatedTask, @PathVariable("id") int taskid) {
		try {

			System.out.println("initialized the taskslist");
			boolean found = false;
			for (int i = 0; i < tasks.size(); i++) {
				TasksPojo existingTask = tasks.get(i);
				if (existingTask.getId() == taskid) {
					existingTask.setTitle(updatedTask.getTitle());
					existingTask.setDescription(updatedTask.getDescription());
					existingTask.setStatus(updatedTask.getStatus());
					existingTask.setDue_date(updatedTask.getDue_date());
					existingTask.setUpdated_at(updatedTask.getUpdated_at());
					existingTask.setCreated_at(updatedTask.getCreated_at());
					found = true;
					System.out.println("updated the taskslist");
					break;
				}
			}

			if (!found) {
				throw new NullPointerException("Id is not found, please enter valid id.");
			}
			mapper.writerWithDefaultPrettyPrinter().writeValue(new File(FILE_PATH), tasks);

			return ResponseEntity.status(HttpStatus.OK).body(tasks);
		} catch (Exception e) {
			e.printStackTrace();
			return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body("Error reading task: " + e.getMessage());
		}
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<?> deleteTasks(@PathVariable("id") int taskid) {
		try {

			System.out.println("initialized the taskslist");
			boolean found = false;
			for (int i = 0; i < tasks.size(); i++) {
				TasksPojo existingTask = tasks.get(i);
				if (existingTask.getId() == taskid) {
					tasks.remove(i);
					found = true;
					break;
				}
			}
			if (!found) {
				throw new NullPointerException("Id is not found, please enter valid id.");
			}
			mapper.writerWithDefaultPrettyPrinter().writeValue(new File(FILE_PATH), tasks);

			return ResponseEntity.status(HttpStatus.OK).body(tasks);
		} catch (NullPointerException e) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Null Field value: " + e.getMessage());
		} catch (Exception e) {
			e.printStackTrace();
			return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body("Error reading task: " + e.getMessage());
		}
	}

	@PatchMapping("/{id}/{status}")
	public ResponseEntity<?> patchTasks(@PathVariable("id") int taskid, @PathVariable("status") String status) {
		try {

			System.out.println("initialized the taskslist");
			boolean found = false;
			boolean statusChanged = false;
			for (int i = 0; i < tasks.size(); i++) {
				TasksPojo existingTask = tasks.get(i);
				if (existingTask.getId() == taskid) {
					System.out.println("taskId is valid");
					if (validStatus(status)) {
						existingTask.setStatus(TaskStatus.valueOf(status.toUpperCase()));
						statusChanged = true;
					}
					found = true;
					break;
				}
			}
			if (!found) {
				throw new NullPointerException("Id is not found, please enter valid id.");
			}
			if (!statusChanged) {
				throw new Exception("Entered status is not valid, please enter a valid status");
			}
			mapper.writerWithDefaultPrettyPrinter().writeValue(new File(FILE_PATH), tasks);

			return ResponseEntity.status(HttpStatus.OK).body(tasks);
		} catch (NullPointerException e) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Null Field value: " + e.getMessage());
		} catch (Exception e) {
			e.printStackTrace();
			return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body("Error: " + e.getMessage());
		}
	}

	private boolean validStatus(String status) {
		try {
			TaskStatus.valueOf(status.toUpperCase());
			return true;
		} catch (IllegalArgumentException e) {
			System.out.println("value is not found/valid, provide valid status");
			return false;
		}
	}

}
