<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="com.jobportal.model.*" %>
<%
    // Check if user is logged in and is admin
    if (session.getAttribute("user") == null || !"ADMIN".equals(session.getAttribute("userRole"))) {
        response.sendRedirect("login.jsp");
        return;
    }

    Job job = (Job) request.getAttribute("job");
    boolean isEdit = job != null;
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title><%= isEdit ? "Edit Job" : "Add Job" %> - Job Portal</title>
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
                <a class="nav-link" href="adminDashboard.jsp">
                    <i class="fas fa-arrow-left me-1"></i>Back to Dashboard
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
                            <i class="fas fa-<%= isEdit ? "edit" : "plus" %> me-2"></i>
                            <%= isEdit ? "Edit Job" : "Add New Job" %>
                        </h4>
                    </div>
                    <div class="card-body">
                        <% String error = (String) request.getAttribute("error");
                           String success = (String) request.getAttribute("success");
                           if (error != null) { %>
                            <div class="alert alert-danger" role="alert">
                                <i class="fas fa-exclamation-triangle me-2"></i><%= error %>
                            </div>
                        <% } %>
                        <% if (success != null) { %>
                            <div class="alert alert-success" role="alert">
                                <i class="fas fa-check-circle me-2"></i><%= success %>
                            </div>
                        <% } %>

                        <form action="JobServlet" method="post">
                            <input type="hidden" name="action" value="<%= isEdit ? "update" : "add" %>">
                            <% if (isEdit) { %>
                                <input type="hidden" name="id" value="<%= job.getId() %>">
                            <% } %>

                            <div class="row">
                                <div class="col-md-6 mb-3">
                                    <label for="title" class="form-label">
                                        <i class="fas fa-briefcase me-2"></i>Job Title *
                                    </label>
                                    <input type="text" class="form-control" id="title" name="title" 
                                           value="<%= isEdit ? job.getTitle() : "" %>" required>
                                </div>
                                <div class="col-md-6 mb-3">
                                    <label for="company" class="form-label">
                                        <i class="fas fa-building me-2"></i>Company *
                                    </label>
                                    <input type="text" class="form-control" id="company" name="company" 
                                           value="<%= isEdit ? job.getCompany() : "" %>" required>
                                </div>
                            </div>

                            <div class="row">
                                <div class="col-md-6 mb-3">
                                    <label for="location" class="form-label">
                                        <i class="fas fa-map-marker-alt me-2"></i>Location
                                    </label>
                                    <input type="text" class="form-control" id="location" name="location" 
                                           value="<%= isEdit ? (job.getLocation() != null ? job.getLocation() : "") : "" %>">
                                </div>
                                <div class="col-md-6 mb-3">
                                    <label for="salary" class="form-label">
                                        <i class="fas fa-dollar-sign me-2"></i>Salary
                                    </label>
                                    <input type="text" class="form-control" id="salary" name="salary" 
                                           value="<%= isEdit ? (job.getSalary() != null ? job.getSalary() : "") : "" %>"
                                           placeholder="e.g., $50,000 - $70,000">
                                </div>
                            </div>

                            <div class="row">
                                <div class="col-md-6 mb-3">
                                    <label for="jobType" class="form-label">
                                        <i class="fas fa-clock me-2"></i>Job Type
                                    </label>
                                    <select class="form-select" id="jobType" name="jobType">
                                        <option value="Full-time" <%= isEdit && "Full-time".equals(job.getJobType()) ? "selected" : "" %>>Full-time</option>
                                        <option value="Part-time" <%= isEdit && "Part-time".equals(job.getJobType()) ? "selected" : "" %>>Part-time</option>
                                        <option value="Contract" <%= isEdit && "Contract".equals(job.getJobType()) ? "selected" : "" %>>Contract</option>
                                        <option value="Internship" <%= isEdit && "Internship".equals(job.getJobType()) ? "selected" : "" %>>Internship</option>
                                    </select>
                                </div>
                                <div class="col-md-6 mb-3">
                                    <label for="deadline" class="form-label">
                                        <i class="fas fa-calendar me-2"></i>Application Deadline
                                    </label>
                                    <input type="date" class="form-control" id="deadline" name="deadline" 
                                           value="<%= isEdit && job.getDeadline() != null ? job.getDeadline().toString() : "" %>">
                                </div>
                            </div>

                            <div class="mb-3">
                                <label for="description" class="form-label">
                                    <i class="fas fa-align-left me-2"></i>Job Description
                                </label>
                                <textarea class="form-control" id="description" name="description" rows="4"
                                          placeholder="Describe the job role, responsibilities, and company culture..."><%= isEdit ? (job.getDescription() != null ? job.getDescription() : "") : "" %></textarea>
                            </div>

                            <div class="mb-3">
                                <label for="requirements" class="form-label">
                                    <i class="fas fa-list-check me-2"></i>Requirements
                                </label>
                                <textarea class="form-control" id="requirements" name="requirements" rows="4"
                                          placeholder="List the required skills, qualifications, and experience..."><%= isEdit ? (job.getRequirements() != null ? job.getRequirements() : "") : "" %></textarea>
                            </div>

                            <div class="d-grid gap-2 d-md-flex justify-content-md-end">
                                <a href="adminDashboard.jsp" class="btn btn-secondary me-md-2">
                                    <i class="fas fa-times me-1"></i>Cancel
                                </a>
                                <button type="submit" class="btn btn-primary">
                                    <i class="fas fa-save me-1"></i><%= isEdit ? "Update Job" : "Create Job" %>
                                </button>
                            </div>
                        </form>
                    </div>
                </div>
            </div>
        </div>
    </div>

    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.1.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>