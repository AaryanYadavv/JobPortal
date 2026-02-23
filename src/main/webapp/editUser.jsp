<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="com.jobportal.model.*" %>
<%
    // Check if user is logged in and is admin
    if (session.getAttribute("user") == null || !"ADMIN".equals(session.getAttribute("userRole"))) {
        response.sendRedirect("login.jsp");
        return;
    }

    User user = (User) request.getAttribute("user");
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Edit User - Job Portal</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.1.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.0.0/css/all.min.css" rel="stylesheet">
</head>
<body>
    <!-- Navigation -->
    <nav class="navbar navbar-expand-lg navbar-dark bg-dark">
        <div class="container-fluid">
            <a class="navbar-brand" href="adminDashboard.jsp">
                <i class="fas fa-shield-alt me-2"></i>Admin Panel
            </a>
            <div class="navbar-nav ms-auto">
                <a class="nav-link" href="UserManagementServlet">
                    <i class="fas fa-arrow-left me-1"></i>Back to Users
                </a>
                <a class="nav-link" href="LogoutServlet">
                    <i class="fas fa-sign-out-alt me-1"></i>Logout
                </a>
            </div>
        </div>
    </nav>

    <div class="container mt-4">
        <div class="row justify-content-center">
            <div class="col-lg-8">
                <div class="card">
                    <div class="card-header">
                        <h4 class="mb-0">
                            <i class="fas fa-user-edit me-2"></i>Edit User Information
                        </h4>
                    </div>
                    <div class="card-body">
                        <% if (user != null) { %>
                        <form action="UserManagementServlet" method="post">
                            <input type="hidden" name="action" value="update">
                            <input type="hidden" name="id" value="<%= user.getId() %>">

                            <div class="row">
                                <div class="col-md-6 mb-3">
                                    <label for="name" class="form-label">
                                        <i class="fas fa-user me-2"></i>Full Name
                                    </label>
                                    <input type="text" class="form-control" id="name" name="name" 
                                           value="<%= user.getName() != null ? user.getName() : "" %>" required>
                                </div>
                                <div class="col-md-6 mb-3">
                                    <label for="email" class="form-label">
                                        <i class="fas fa-envelope me-2"></i>Email (Read Only)
                                    </label>
                                    <input type="email" class="form-control" id="email" 
                                           value="<%= user.getEmail() != null ? user.getEmail() : "" %>" readonly>
                                </div>
                            </div>

                            <div class="mb-3">
                                <label for="phone" class="form-label">
                                    <i class="fas fa-phone me-2"></i>Phone Number
                                </label>
                                <input type="tel" class="form-control" id="phone" name="phone" 
                                       value="<%= user.getPhone() != null ? user.getPhone() : "" %>">
                            </div>

                            <div class="mb-3">
                                <label for="address" class="form-label">
                                    <i class="fas fa-map-marker-alt me-2"></i>Address
                                </label>
                                <textarea class="form-control" id="address" name="address" rows="2"><%= user.getAddress() != null ? user.getAddress() : "" %></textarea>
                            </div>

                            <div class="row">
                                <div class="col-md-6 mb-3">
                                    <label for="qualification" class="form-label">
                                        <i class="fas fa-graduation-cap me-2"></i>Qualification
                                    </label>
                                    <input type="text" class="form-control" id="qualification" name="qualification" 
                                           value="<%= user.getQualification() != null ? user.getQualification() : "" %>">
                                </div>
                                <div class="col-md-6 mb-3">
                                    <label for="experience" class="form-label">
                                        <i class="fas fa-briefcase me-2"></i>Experience
                                    </label>
                                    <input type="text" class="form-control" id="experience" name="experience" 
                                           value="<%= user.getExperience() != null ? user.getExperience() : "" %>">
                                </div>
                            </div>

                            <div class="mb-3">
                                <label for="skills" class="form-label">
                                    <i class="fas fa-tools me-2"></i>Skills
                                </label>
                                <textarea class="form-control" id="skills" name="skills" rows="2"><%= user.getSkills() != null ? user.getSkills() : "" %></textarea>
                            </div>

                            <div class="d-grid gap-2 d-md-flex justify-content-md-end">
                                <a href="UserManagementServlet" class="btn btn-secondary me-md-2">
                                    <i class="fas fa-times me-1"></i>Cancel
                                </a>
                                <button type="submit" class="btn btn-primary">
                                    <i class="fas fa-save me-1"></i>Update User
                                </button>
                            </div>
                        </form>
                        <% } else { %>
                            <div class="alert alert-danger">
                                <i class="fas fa-exclamation-triangle me-2"></i>User not found.
                            </div>
                            <a href="UserManagementServlet" class="btn btn-primary">
                                <i class="fas fa-arrow-left me-1"></i>Back to Users
                            </a>
                        <% } %>
                    </div>
                </div>
            </div>
        </div>
    </div>

    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.1.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>