package com.jobportal.dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import com.jobportal.model.Job;
import com.jobportal.util.DBConnection;

public class JobDAO {

    // Add new job
    public boolean addJob(Job job) {
        String query = "INSERT INTO jobs (title, company, location, description, requirements, salary, job_type, posted_by, deadline) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setString(1, job.getTitle());
            stmt.setString(2, job.getCompany());
            stmt.setString(3, job.getLocation());
            stmt.setString(4, job.getDescription());
            stmt.setString(5, job.getRequirements());
            stmt.setString(6, job.getSalary());
            stmt.setString(7, job.getJobType());
            stmt.setInt(8, job.getPostedBy());
            stmt.setDate(9, job.getDeadline());

            int result = stmt.executeUpdate();
            return result > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Get all active jobs
    public List<Job> getAllJobs() {
        List<Job> jobs = new ArrayList<>();
        String query = "SELECT * FROM jobs WHERE status = 'ACTIVE' ORDER BY posted_date DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Job job = new Job();
                job.setId(rs.getInt("id"));
                job.setTitle(rs.getString("title"));
                job.setCompany(rs.getString("company"));
                job.setLocation(rs.getString("location"));
                job.setDescription(rs.getString("description"));
                job.setRequirements(rs.getString("requirements"));
                job.setSalary(rs.getString("salary"));
                job.setJobType(rs.getString("job_type"));
                job.setPostedBy(rs.getInt("posted_by"));
                job.setPostedDate(rs.getTimestamp("posted_date"));
                job.setDeadline(rs.getDate("deadline"));
                job.setStatus(rs.getString("status"));
                jobs.add(job);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return jobs;
    }

    // Get job by ID
    public Job getJobById(int id) {
        Job job = null;
        String query = "SELECT * FROM jobs WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                job = new Job();
                job.setId(rs.getInt("id"));
                job.setTitle(rs.getString("title"));
                job.setCompany(rs.getString("company"));
                job.setLocation(rs.getString("location"));
                job.setDescription(rs.getString("description"));
                job.setRequirements(rs.getString("requirements"));
                job.setSalary(rs.getString("salary"));
                job.setJobType(rs.getString("job_type"));
                job.setPostedBy(rs.getInt("posted_by"));
                job.setPostedDate(rs.getTimestamp("posted_date"));
                job.setDeadline(rs.getDate("deadline"));
                job.setStatus(rs.getString("status"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return job;
    }

    // Update job
    public boolean updateJob(Job job) {
        String query = "UPDATE jobs SET title = ?, company = ?, location = ?, description = ?, requirements = ?, salary = ?, job_type = ?, deadline = ? WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setString(1, job.getTitle());
            stmt.setString(2, job.getCompany());
            stmt.setString(3, job.getLocation());
            stmt.setString(4, job.getDescription());
            stmt.setString(5, job.getRequirements());
            stmt.setString(6, job.getSalary());
            stmt.setString(7, job.getJobType());
            stmt.setDate(8, job.getDeadline());
            stmt.setInt(9, job.getId());

            int result = stmt.executeUpdate();
            return result > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Delete job
    public boolean deleteJob(int id) {
        String query = "UPDATE jobs SET status = 'INACTIVE' WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, id);
            int result = stmt.executeUpdate();
            return result > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Search jobs by keyword
    public List<Job> searchJobs(String keyword) {
        List<Job> jobs = new ArrayList<>();
        String query = "SELECT * FROM jobs WHERE status = 'ACTIVE' AND (title LIKE ? OR company LIKE ? OR location LIKE ?) ORDER BY posted_date DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            String searchPattern = "%" + keyword + "%";
            stmt.setString(1, searchPattern);
            stmt.setString(2, searchPattern);
            stmt.setString(3, searchPattern);

            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Job job = new Job();
                job.setId(rs.getInt("id"));
                job.setTitle(rs.getString("title"));
                job.setCompany(rs.getString("company"));
                job.setLocation(rs.getString("location"));
                job.setDescription(rs.getString("description"));
                job.setRequirements(rs.getString("requirements"));
                job.setSalary(rs.getString("salary"));
                job.setJobType(rs.getString("job_type"));
                job.setPostedBy(rs.getInt("posted_by"));
                job.setPostedDate(rs.getTimestamp("posted_date"));
                job.setDeadline(rs.getDate("deadline"));
                job.setStatus(rs.getString("status"));
                jobs.add(job);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return jobs;
    }

    // Apply for job
    public boolean applyForJob(int userId, int jobId, String coverLetter) {
        String query = "INSERT INTO applications (user_id, job_id, cover_letter) VALUES (?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, userId);
            stmt.setInt(2, jobId);
            stmt.setString(3, coverLetter);

            int result = stmt.executeUpdate();
            return result > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Check if user already applied for job
    public boolean hasUserApplied(int userId, int jobId) {
        String query = "SELECT COUNT(*) FROM applications WHERE user_id = ? AND job_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, userId);
            stmt.setInt(2, jobId);

            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    // Get user's applied jobs
    public List<Job> getUserAppliedJobs(int userId) {
        List<Job> jobs = new ArrayList<>();
        String query = "SELECT j.*, a.applied_date, a.status as application_status FROM jobs j " +
                      "JOIN applications a ON j.id = a.job_id WHERE a.user_id = ? ORDER BY a.applied_date DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Job job = new Job();
                job.setId(rs.getInt("id"));
                job.setTitle(rs.getString("title"));
                job.setCompany(rs.getString("company"));
                job.setLocation(rs.getString("location"));
                job.setDescription(rs.getString("description"));
                job.setRequirements(rs.getString("requirements"));
                job.setSalary(rs.getString("salary"));
                job.setJobType(rs.getString("job_type"));
                jobs.add(job);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return jobs;
    }
}