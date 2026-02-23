package com.jobportal.controller;

import java.io.IOException;
import java.util.List;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import com.jobportal.dao.UserDAO;
import com.jobportal.model.User;


public class UserManagementServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private UserDAO userDAO = new UserDAO();

    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || !"ADMIN".equals(session.getAttribute("userRole"))) {
            response.sendRedirect("login.jsp");
            return;
        }

        String action = request.getParameter("action");

        if (action == null) {
            action = "list";
        }

        switch (action) {
            case "list":
                listUsers(request, response);
                break;
            case "edit":
                editUser(request, response);
                break;
            case "delete":
                deleteUser(request, response);
                break;
            case "view":
                viewUser(request, response);
                break;
            default:
                listUsers(request, response);
                break;
        }
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || !"ADMIN".equals(session.getAttribute("userRole"))) {
            response.sendRedirect("login.jsp");
            return;
        }

        String action = request.getParameter("action");

        if ("update".equals(action)) {
            updateUser(request, response);
        } else {
            doGet(request, response);
        }
    }

    private void listUsers(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {

        List<User> users = userDAO.getAllUsers();
        request.setAttribute("users", users);
        request.getRequestDispatcher("editUser.jsp").forward(request, response);
    }

    private void editUser(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {

        int userId = Integer.parseInt(request.getParameter("id"));
        User user = userDAO.getUserById(userId);

        if (user != null) {
            request.setAttribute("user", user);
            request.getRequestDispatcher("editUser.jsp").forward(request, response);
        } else {
            response.sendRedirect("UserManagementServlet");
        }
    }

    private void updateUser(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {

        int userId = Integer.parseInt(request.getParameter("id"));
        String name = request.getParameter("name");
        String phone = request.getParameter("phone");
        String address = request.getParameter("address");
        String qualification = request.getParameter("qualification");
        String experience = request.getParameter("experience");
        String skills = request.getParameter("skills");

        User user = new User();
        user.setId(userId);
        user.setName(name != null ? name.trim() : "");
        user.setPhone(phone != null ? phone.trim() : "");
        user.setAddress(address != null ? address.trim() : "");
        user.setQualification(qualification != null ? qualification.trim() : "");
        user.setExperience(experience != null ? experience.trim() : "");
        user.setSkills(skills != null ? skills.trim() : "");

        if (userDAO.updateUser(user)) {
            request.setAttribute("success", "User updated successfully!");
        } else {
            request.setAttribute("error", "Failed to update user");
        }

        response.sendRedirect("UserManagementServlet");
    }

    private void deleteUser(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {

        int userId = Integer.parseInt(request.getParameter("id"));

        if (userDAO.deleteUser(userId)) {
            request.setAttribute("success", "User deleted successfully!");
        } else {
            request.setAttribute("error", "Failed to delete user");
        }

        response.sendRedirect("UserManagementServlet");
    }

    private void viewUser(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {

        int userId = Integer.parseInt(request.getParameter("id"));
        User user = userDAO.getUserById(userId);

        if (user != null) {
            request.setAttribute("user", user);
            request.getRequestDispatcher("viewUser.jsp").forward(request, response);
        } else {
            response.sendRedirect("UserManagementServlet");
        }
    }
}