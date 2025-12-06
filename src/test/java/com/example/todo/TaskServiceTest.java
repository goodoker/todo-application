package com.example.todo;

import com.example.todo.model.Task;
import com.example.todo.service.TaskService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @InjectMocks
    private TaskService taskService;

    private Task task1;
    private Task task2;

    @BeforeEach
    void setUp() {
        taskService = new TaskService();
        task1 = new Task(null, "Test Task 1");
        task2 = new Task(null, "Test Task 2");
    }

    @Test
    void createTask_ShouldAssignIdAndCreationDate() {
        Task created = taskService.createTask(task1);

        assertNotNull(created.getId());
        assertEquals("Test Task 1", created.getTitle());
        assertFalse(created.isCompleted());
        assertNotNull(created.getCreatedAt());
    }

    @Test
    void getAllTasks_ShouldReturnAllTasks() {
        taskService.createTask(task1);
        taskService.createTask(task2);

        List<Task> tasks = taskService.getAllTasks();

        assertEquals(2, tasks.size());
        assertEquals("Test Task 1", tasks.get(0).getTitle());
        assertEquals("Test Task 2", tasks.get(1).getTitle());
    }

    @Test
    void getTaskById_ExistingId_ShouldReturnTask() {
        Task created = taskService.createTask(task1);
        Long id = created.getId();

        Task found = taskService.getTaskById(id);

        assertEquals(id, found.getId());
        assertEquals("Test Task 1", found.getTitle());
    }

    @Test
    void getTaskById_NonExistingId_ShouldThrowException() {
        assertThrows(TaskNotFoundException.class, () -> {
            taskService.getTaskById(999L);
        });
    }

    @Test
    void updateTask_ShouldUpdateTitleAndCompletion() {
        Task created = taskService.createTask(task1);
        Long id = created.getId();

        Task updateData = new Task();
        updateData.setTitle("Updated Title");
        updateData.setCompleted(true);

        Task updated = taskService.updateTask(id, updateData);

        assertEquals("Updated Title", updated.getTitle());
        assertTrue(updated.isCompleted());
        assertEquals(id, updated.getId());
    }

    @Test
    void deleteTask_ShouldRemoveTask() {
        Task created = taskService.createTask(task1);
        Long id = created.getId();

        assertEquals(1, taskService.getAllTasks().size());

        taskService.deleteTask(id);

        assertEquals(0, taskService.getAllTasks().size());
    }

    @Test
    void toggleTaskCompletion_ShouldToggleCompletionStatus() {
        Task created = taskService.createTask(task1);
        Long id = created.getId();

        assertFalse(taskService.getTaskById(id).isCompleted());

        Task toggled = taskService.toggleTaskCompletion(id);

        assertTrue(toggled.isCompleted());

        Task toggledAgain = taskService.toggleTaskCompletion(id);

        assertFalse(toggledAgain.isCompleted());
    }
}