package com.jobportal.controller;

import java.io.IOException;
import java.sql.Date;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.List;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import com.jobportal.dao.JobDAO;
import com.jobportal.model.Job;
import com.jobportal.model.User;


public class JobServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private JobDAO jobDAO = new JobDAO();

    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {

        String action = request.getParameter("action");

        if (action == null) {
            action = "list";
        }

        switch (action) {
            case "list":
                listJobs(request, response);
                break;
            case "view":
                viewJob(request, response);
                break;
            case "edit":
                editJob(request, response);
                break;
            case "delete":
                deleteJob(request, response);
                break;
            case "search":
                searchJobs(request, response);
                break;
            case "myApplications":
                myApplications(request, response);
                break;
            default:
                listJobs(request, response);
                break;
        }
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {

        String action = request.getParameter("action");

        if ("add".equals(action)) {
            addJob(request, response);
        } else if ("update".equals(action)) {
            updateJob(request, response);
        } else {
            doGet(request, response);
        }
    }

    private void listJobs(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {

        List<Job> jobs = jobDAO.getAllJobs();
        request.setAttribute("jobs", jobs);

        HttpSession session = request.getSession(false);
        if (session != null && "ADMIN".equals(session.getAttribute("userRole"))) {
            request.getRequestDispatcher("adminDashboard.jsp").forward(request, response);
        } else {
            request.getRequestDispatcher("userDashboard.jsp").forward(request, response);
        }
    }

    private void viewJob(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {

        int jobId = Integer.parseInt(request.getParameter("id"));
        Job job = jobDAO.getJobById(jobId);

        if (job != null) {
            request.setAttribute("job", job);

            // Check if user has already applied
            HttpSession session = request.getSession(false);
            if (session != null) {
                Integer userId = (Integer) session.getAttribute("userId");
                if (userId != null) {
                    boolean hasApplied = jobDAO.hasUserApplied(userId, jobId);
                    request.setAttribute("hasApplied", hasApplied);
                }
            }

            request.getRequestDispatcher("jobDetails.jsp").forward(request, response);
        } else {
            response.sendRedirect("JobServlet");
        }
    }

    private void addJob(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || !"ADMIN".equals(session.getAttribute("userRole"))) {
            response.sendRedirect("login.jsp");
            return;
        }

        String title = request.getParameter("title");
        String company = request.getParameter("company");
        String location = request.getParameter("location");
        String description = request.getParameter("description");
        String requirements = request.getParameter("requirements");
        String salary = request.getParameter("salary");
        String jobType = request.getParameter("jobType");
        String deadlineStr = request.getParameter("deadline");

        // Validation
        if (title == null || company == null || title.trim().isEmpty() || company.trim().isEmpty()) {
            request.setAttribute("error", "Title and Company are required");
            request.getRequestDispatcher("editJob.jsp").forward(request, response);
            return;
        }

        Job job = new Job();
        job.setTitle(title.trim());
        job.setCompany(company.trim());
        job.setLocation(location != null ? location.trim() : "");
        job.setDescription(description != null ? description.trim() : "");
        job.setRequirements(requirements != null ? requirements.trim() : "");
        job.setSalary(salary != null ? salary.trim() : "");
        job.setJobType(jobType != null ? jobType : "Full-time");
        job.setPostedBy((Integer) session.getAttribute("userId"));

        // Parse deadline
        if (deadlineStr != null && !deadlineStr.trim().isEmpty()) {
            try {
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
                java.util.Date parsedDate = sdf.parse(deadlineStr);
                job.setDeadline(new Date(parsedDate.getTime()));
            } catch (ParseException e) {
                request.setAttribute("error", "Invalid deadline format");
                request.getRequestDispatcher("editJob.jsp").forward(request, response);
                return;
            }
        }

        if (jobDAO.addJob(job)) {
            request.setAttribute("success", "Job posted successfully!");
            response.sendRedirect("adminDashboard.jsp");
        } else {
            request.setAttribute("error", "Failed to post job");
            request.getRequestDispatcher("editJob.jsp").forward(request, response);
        }
    }

    private void editJob(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {

        int jobId = Integer.parseInt(request.getParameter("id"));
        Job job = jobDAO.getJobById(jobId);

        if (job != null) {
            request.setAttribute("job", job);
            request.getRequestDispatcher("editJob.jsp").forward(request, response);
        } else {
            response.sendRedirect("JobServlet");
        }
    }

    private void updateJob(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || !"ADMIN".equals(session.getAttribute("userRole"))) {
            response.sendRedirect("login.jsp");
            return;
        }

        int jobId = Integer.parseInt(request.getParameter("id"));
        String title = request.getParameter("title");
        String company = request.getParameter("company");
        String location = request.getParameter("location");
        String description = request.getParameter("description");
        String requirements = request.getParameter("requirements");
        String salary = request.getParameter("salary");
        String jobType = request.getParameter("jobType");
        String deadlineStr = request.getParameter("deadline");

        Job job = new Job();
        job.setId(jobId);
        job.setTitle(title.trim());
        job.setCompany(company.trim());
        job.setLocation(location != null ? location.trim() : "");
        job.setDescription(description != null ? description.trim() : "");
        job.setRequirements(requirements != null ? requirements.trim() : "");
        job.setSalary(salary != null ? salary.trim() : "");
        job.setJobType(jobType != null ? jobType : "Full-time");

        // Parse deadline
        if (deadlineStr != null && !deadlineStr.trim().isEmpty()) {
            try {
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
                java.util.Date parsedDate = sdf.parse(deadlineStr);
                job.setDeadline(new Date(parsedDate.getTime()));
            } catch (ParseException e) {
                request.setAttribute("error", "Invalid deadline format");
                editJob(request, response);
                return;
            }
        }

        if (jobDAO.updateJob(job)) {
            request.setAttribute("success", "Job updated successfully!");
            response.sendRedirect("adminDashboard.jsp");
        } else {
            request.setAttribute("error", "Failed to update job");
            editJob(request, response);
        }
    }

    private void deleteJob(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || !"ADMIN".equals(session.getAttribute("userRole"))) {
            response.sendRedirect("login.jsp");
            return;
        }

        int jobId = Integer.parseInt(request.getParameter("id"));

        if (jobDAO.deleteJob(jobId)) {
            request.setAttribute("success", "Job deleted successfully!");
        } else {
            request.setAttribute("error", "Failed to delete job");
        }

        response.sendRedirect("adminDashboard.jsp");
    }

    private void searchJobs(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {

        String keyword = request.getParameter("keyword");
        List<Job> jobs;

        if (keyword != null && !keyword.trim().isEmpty()) {
            jobs = jobDAO.searchJobs(keyword.trim());
        } else {
            jobs = jobDAO.getAllJobs();
        }

        request.setAttribute("jobs", jobs);
        request.setAttribute("keyword", keyword);
        request.getRequestDispatcher("userDashboard.jsp").forward(request, response);
    }

    private void myApplications(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null) {
            response.sendRedirect("login.jsp");
            return;
        }

        Integer userId = (Integer) session.getAttribute("userId");
        if (userId != null) {
            List<Job> appliedJobs = jobDAO.getUserAppliedJobs(userId);
            request.setAttribute("appliedJobs", appliedJobs);
        }

        request.getRequestDispatcher("myApplications.jsp").forward(request, response);
    }
}