package com.msdev.servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.msdev.dao.JdbcTaskRepository;
import com.msdev.dao.connection.DataSource;
import com.msdev.dto.TaskRequestDto;
import com.msdev.service.TaskService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/api/tasks/*")
public class TaskServlet extends HttpServlet {

    private TaskService taskService;
    private ObjectMapper objectMapper;

    @Override
    public void init() throws ServletException {
        taskService = new TaskService(new JdbcTaskRepository(new DataSource()));
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            resp.setContentType("application/json");
            var taskRequestDto = objectMapper.readValue(req.getReader(),
                    TaskRequestDto.class);
            var taskResponseDto = taskService.createTask(taskRequestDto);
            var json = objectMapper.writeValueAsString(taskResponseDto);
            resp.setStatus(HttpServletResponse.SC_CREATED);
            resp.getWriter().write(json);
        } catch (IllegalArgumentException ex) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().write("{\"error\": \""+ex.getMessage()+"\"}");
        } catch (Exception ex) {
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().write("{\"error\": \""+ex.getMessage()+"\"}");
        }
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json");
        var pathInfo = req.getPathInfo();
        try {
            if (pathInfo == null || pathInfo.equals("/")) {
                var tasks = taskService.getAllTasks();
                var json = objectMapper.writeValueAsString(tasks);
                resp.getWriter().write(json);
                resp.setStatus(HttpServletResponse.SC_OK);
            } else if (pathInfo.matches("/\\d+")) {
                var task = taskService.getTaskById(Integer.parseInt(pathInfo.substring(1)));
                var json = objectMapper.writeValueAsString(task);
                resp.getWriter().write(json);
                resp.setStatus(HttpServletResponse.SC_OK);
            } else {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            }
        } catch (RuntimeException ex) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            resp.getWriter().write("{\"error\": \""+ex.getMessage()+"\"}");
        } catch (Exception ex) {
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().write("{\"error\": \""+ex.getMessage()+"\"}");
        }
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json");
        try {
            var taskRequestDto = objectMapper.readValue(req.getReader(), TaskRequestDto.class);
            var id = req.getPathInfo();
            if (id == null || id.equals("/")) {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                return;
            } else if (id.matches("/\\d+")) {
                var taskResponseDto = taskService.updateTask(taskRequestDto, Integer.parseInt(id.substring(1)));
                var json = objectMapper.writeValueAsString(taskResponseDto);
                resp.getWriter().write(json);
                resp.setStatus(HttpServletResponse.SC_OK);
            } else {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            }
        } catch (RuntimeException ex) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            resp.getWriter().write("{\"error\": \""+ex.getMessage()+"\"}");
        } catch (Exception ex) {
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().write("{\"error\": \""+ex.getMessage()+"\"}");
        }
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json");
        try {
            var id = req.getPathInfo();
            if (id == null || id.equals("/")) {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            } else if (id.matches("/\\d+")) {
                var ifDeleted = taskService.deleteById(Integer.parseInt(id.substring(1)));
                if (ifDeleted) {
                    resp.setStatus(HttpServletResponse.SC_NO_CONTENT);
                }
            }
        } catch (NumberFormatException ex) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().write("{\"error\": \""+ex.getMessage()+"\"}");
        }
    }

    @Override
    protected void doPatch(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json");
        var id = req.getPathInfo();
        try {
            if (id == null || id.equals("/")) {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            } else if (id.matches("/\\d+")) {
                var ifCompleted = taskService.completeTask(Integer.parseInt(id.substring(1)));
                if (ifCompleted) {
                    resp.setStatus(HttpServletResponse.SC_NO_CONTENT);
                } else {
                    resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
                }
            }
        } catch (NumberFormatException ex) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().write("{\"error\": \""+ex.getMessage()+"\"}");
        }
    }
}
