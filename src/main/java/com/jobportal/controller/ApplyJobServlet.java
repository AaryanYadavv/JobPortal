package com.jobportal.controller;

import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import com.jobportal.dao.JobDAO;
import com.jobportal.model.Job;


public class ApplyJobServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private JobDAO jobDAO = new JobDAO();

    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null) {
            response.sendRedirect("login.jsp");
            return;
        }

        Integer userId = (Integer) session.getAttribute("userId");
        String userRole = (String) session.getAttribute("userRole");

        if (userId == null || !"USER".equals(userRole)) {
            response.sendRedirect("login.jsp");
            return;
        }

        int jobId = Integer.parseInt(request.getParameter("jobId"));
        String coverLetter = request.getParameter("coverLetter");

        // Check if user has already applied
        if (jobDAO.hasUserApplied(userId, jobId)) {
            request.setAttribute("error", "You have already applied for this job!");
            Job job = jobDAO.getJobById(jobId);
            request.setAttribute("job", job);
            request.setAttribute("hasApplied", true);
            request.getRequestDispatcher("jobDetails.jsp").forward(request, response);
            return;
        }

        // Apply for the job
        if (jobDAO.applyForJob(userId, jobId, coverLetter)) {
            request.setAttribute("success", "Application submitted successfully!");
        } else {
            request.setAttribute("error", "Failed to submit application. Please try again.");
        }

        // Redirect back to job details
        Job job = jobDAO.getJobById(jobId);
        request.setAttribute("job", job);
        request.setAttribute("hasApplied", true);
        request.getRequestDispatcher("jobDetails.jsp").forward(request, response);
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        response.sendRedirect("userDashboard.jsp");
    }
}