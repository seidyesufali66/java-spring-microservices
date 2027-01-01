package net.javaguide.todo.service;

import net.javaguide.todo.dto.TodoDto;

import java.util.List;

public interface TodoService {
    TodoDto addTodo(TodoDto todoDto);
TodoDto updateTodo(TodoDto todoDto, Long id);
void deleteTodo(Long id);
TodoDto getTodoById(Long id);
List<TodoDto> getAllTodos();
public TodoDto completedTodo(Long id);
    public TodoDto inCompletedTodo(Long id);
}
