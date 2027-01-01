package net.javaguide.todo.controller;

import lombok.AllArgsConstructor;
import net.javaguide.todo.dto.TodoDto;
import net.javaguide.todo.service.TodoService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@AllArgsConstructor
@CrossOrigin("*")
@RestController
@RequestMapping("/api/todos")
public class TodoController {
    private TodoService todoService;
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("add-todo")
    public ResponseEntity<TodoDto> addTodo(@RequestBody TodoDto todoDto){
      TodoDto savedTodoDto=  todoService.addTodo(todoDto);
        return new ResponseEntity<>(savedTodoDto, HttpStatus.CREATED);
    }

    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    @GetMapping("{id}")
    public ResponseEntity<TodoDto> getTodoById(@PathVariable Long id){
        TodoDto todoDto = todoService.getTodoById(id);
        return new ResponseEntity<>(todoDto, HttpStatus.OK);
    }
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
   @GetMapping
    public ResponseEntity<List<TodoDto>> getAllTodos(){
        List<TodoDto> todoDtos = todoService.getAllTodos();
        return new ResponseEntity<>(todoDtos, HttpStatus.OK);
    }
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("update/{id}")
    public ResponseEntity<TodoDto> updateTodo(@RequestBody TodoDto todoDto, @PathVariable Long id){
        TodoDto updatedTodoDto = todoService.updateTodo(todoDto, id);
        return new ResponseEntity<>(updatedTodoDto, HttpStatus.OK);
    }
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("delete/{id}")
    public ResponseEntity<Void> deleteTodo(@PathVariable Long id){
        todoService.deleteTodo(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    @PatchMapping("completed/{id}")
    public ResponseEntity<TodoDto> completedTodo(@PathVariable Long id){
        TodoDto completedTodoDto = todoService.completedTodo(id);
        return new ResponseEntity<>(completedTodoDto, HttpStatus.OK);
    }
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
        @PatchMapping("incompleted/{id}")
    public ResponseEntity<TodoDto> inCompletedTodo(@PathVariable Long id){
        TodoDto inCompletedTodoDto = todoService.inCompletedTodo(id);
        return new ResponseEntity<>(inCompletedTodoDto, HttpStatus.OK);
    }
}
