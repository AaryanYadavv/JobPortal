<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="java.util.*" %>
<%@ page import="com.jobportal.model.*" %>
<%@ page import="com.jobportal.dao.*" %>
<%
    // Check if user is logged in
    if (session.getAttribute("user") == null) {
        response.sendRedirect("login.jsp");
        return;
    }

    User currentUser = (User) session.getAttribute("user");

    // Get jobs data
    JobDAO jobDAO = new JobDAO();
    List<Job> jobs = (List<Job>) request.getAttribute("jobs");
    if (jobs == null) {
        jobs = jobDAO.getAllJobs();
    }

    String keyword = (String) request.getAttribute("keyword");
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>User Dashboard - Job Portal</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.1.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.0.0/css/all.min.css" rel="stylesheet">
</head>
<body>
    <!-- Navigation -->
    <nav class="navbar navbar-expand-lg navbar-dark bg-primary">
        <div class="container-fluid">
            <a class="navbar-brand" href="#">
                <i class="fas fa-briefcase me-2"></i>Job Portal
            </a>
            <div class="navbar-nav ms-auto">
                <span class="navbar-text me-3">Welcome, <%= currentUser.getName() %></span>
                <a class="nav-link" href="JobServlet?action=myApplications">
                    <i class="fas fa-file-alt me-1"></i>My Applications
                </a>
               <a class="nav-link" href="${pageContext.request.contextPath}/logout">
                    <i class="fas fa-sign-out-alt me-1"></i>Logout
                </a>
            </div>
        </div>
    </nav>

    <div class="container-fluid mt-4">
        <div class="row">
            <!-- Search Section -->
            <div class="col-12 mb-4">
                <div class="card">
                    <div class="card-header">
                        <h5 class="mb-0"><i class="fas fa-search me-2"></i>Search Jobs</h5>
                    </div>
                    <div class="card-body">
                        <form action="JobServlet" method="get" class="row g-3">
                            <input type="hidden" name="action" value="search">
                            <div class="col-md-8">
                                <input type="text" class="form-control" name="keyword" 
                                       placeholder="Search by job title, company, or location..." 
                                       value="<%= keyword != null ? keyword : "" %>">
                            </div>
                            <div class="col-md-4">
                                <button type="submit" class="btn btn-primary w-100">
                                    <i class="fas fa-search me-1"></i>Search Jobs
                                </button>
                            </div>
                        </form>
                    </div>
                </div>
            </div>

            <!-- Jobs List -->
            <div class="col-12">
                <div class="card">
                    <div class="card-header d-flex justify-content-between align-items-center">
                        <h5 class="mb-0">
                            <i class="fas fa-briefcase me-2"></i>
                            <%= keyword != null ? "Search Results for '" + keyword + "'" : "Available Jobs" %>
                        </h5>
                        <span class="badge bg-secondary"><%= jobs.size() %> Jobs Found</span>
                    </div>
                    <div class="card-body">
                        <% if (jobs.isEmpty()) { %>
                            <div class="text-center py-5">
                                <i class="fas fa-briefcase fa-3x text-muted mb-3"></i>
                                <h5 class="text-muted">No jobs found</h5>
                                <p class="text-muted">Try adjusting your search criteria</p>
                            </div>
                        <% } else { %>
                            <div class="row">
                                <% for (Job job : jobs) { %>
                                <div class="col-lg-6 col-md-12 mb-4">
                                    <div class="card h-100 shadow-sm">
                                        <div class="card-body">
                                            <div class="d-flex justify-content-between align-items-start mb-2">
                                                <h5 class="card-title text-primary"><%= job.getTitle() %></h5>
                                                <span class="badge bg-info"><%= job.getJobType() %></span>
                                            </div>
                                            <h6 class="card-subtitle mb-2 text-muted">
                                                <i class="fas fa-building me-1"></i><%= job.getCompany() %>
                                            </h6>
                                            <p class="text-muted mb-2">
                                                <i class="fas fa-map-marker-alt me-1"></i><%= job.getLocation() %>
                                            </p>
                                            <% if (job.getSalary() != null && !job.getSalary().isEmpty()) { %>
                                            <p class="text-success mb-2">
                                                <i class="fas fa-dollar-sign me-1"></i><%= job.getSalary() %>
                                            </p>
                                            <% } %>
                                            <p class="card-text">
                                                <%= job.getDescription() != null ? 
                                                    (job.getDescription().length() > 100 ? 
                                                     job.getDescription().substring(0, 100) + "..." : 
                                                     job.getDescription()) : "" %>
                                            </p>
                                            <small class="text-muted">
                                                Posted: <%= job.getPostedDate() != null ? job.getPostedDate().toString().substring(0, 10) : "N/A" %>
                                            </small>
                                        </div>
                                        <div class="card-footer bg-transparent">
                                            <a href="JobServlet?action=view&id=<%= job.getId() %>" class="btn btn-primary">
                                                <i class="fas fa-eye me-1"></i>View Details
                                            </a>
                                        </div>
                                    </div>
                                </div>
                                <% } %>
                            </div>
                        <% } %>
                    </div>
                </div>
            </div>
        </div>
    </div>

    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.1.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>