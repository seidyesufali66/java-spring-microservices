package net.javaguide.todo.service.impl;

import lombok.AllArgsConstructor;
import net.javaguide.todo.Exception.ResourceNotFoundExcetion;
import net.javaguide.todo.dto.TodoDto;
import net.javaguide.todo.entity.Todo;
import net.javaguide.todo.repository.TodoRepository;
import net.javaguide.todo.service.TodoService;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@AllArgsConstructor
@Service
public class TodoServiceImpl implements TodoService {
    private ModelMapper modelMapper;
    // constructor based dependency injecttion
    private TodoRepository todoRepository;
    @Override
    public TodoDto addTodo(TodoDto todoDto) {
        Todo todo =modelMapper.map(todoDto, Todo.class);
        Todo savedTodo = todoRepository.save(todo);
       TodoDto savedTodoDto=modelMapper.map(todo, TodoDto.class);
        return savedTodoDto;
    }

    @Override
    public TodoDto updateTodo(TodoDto todoDto, Long id) {
        Todo todo = todoRepository.findById(id).orElseThrow(()->new ResourceNotFoundExcetion("Todo Not found with the Id "+id));
        todo.setTitle(todoDto.getTitle());
        todo.setDescription(todoDto.getDescription());
        todo.setCompleted(todoDto.getCompleted());
        Todo savedTodo=todoRepository.save(todo);
        return modelMapper.map(savedTodo, TodoDto.class);
    }

    @Override
    public void deleteTodo(Long id) {
        Todo todo = todoRepository.findById(id).orElseThrow(()->new ResourceNotFoundExcetion("Todo Not found with the Id "+id));
          todoRepository.deleteById(id);

    }

    @Override
    public TodoDto getTodoById(Long id) {
        //Todo todo =todoRepository.findAllById(id).get();
        Todo todo = todoRepository.findById(id).get();

        return modelMapper.map(todo, TodoDto.class);
    }

    @Override
    public List<TodoDto> getAllTodos() {
        List<Todo> todos = todoRepository.findAll();
        return todos.stream().map((todo)->modelMapper.map(todo, TodoDto.class)).toList();
    }

    @Override
    public TodoDto completedTodo(Long id) {
      Todo todo=  todoRepository.findById(id).orElseThrow(()->new ResourceNotFoundExcetion("The tod with the give id in not fund "));
      todo.setCompleted(Boolean.TRUE);
      Todo savedTodo=todoRepository.save(todo);
      return modelMapper.map(savedTodo, TodoDto.class);
    }
    public TodoDto inCompletedTodo(Long id) {
        Todo todo=  todoRepository.findById(id).orElseThrow(()->new ResourceNotFoundExcetion("The tod with the give id in not fund "));
        todo.setCompleted(Boolean.FALSE);
        Todo savedTodo=todoRepository.save(todo);
        return modelMapper.map(savedTodo, TodoDto.class);
    }
}
