package com.smmagency.web.form;

import com.smmagency.model.ContentCreator;
import com.smmagency.model.Department;
import com.smmagency.model.Employee;
import com.smmagency.model.EmployeeFactory;
import com.smmagency.model.Role;
import com.smmagency.model.SocialMediaManager;
import com.smmagency.model.Targetologist;

/**
 * Flat object bound to the HTML form. Employee is abstract,
 * so the form keeps all fields and builds the right subclass in {@link #toEmployee()}.
 */
public class EmployeeForm {

    private Role role = Role.SMM_MANAGER;
    private String fullName;
    private String email;
    private String password;
    private int experienceYears;
    private double baseSalary;
    private Long departmentId;

    private String platform;
    private int followersCount;
    private String contentType;
    private int weeklyVideos;
    private double adBudget;
    private double conversionRate;

    public static EmployeeForm from(Employee employee) {
        EmployeeForm form = new EmployeeForm();
        form.role = employee.getRole();
        form.fullName = employee.getFullName();
        form.email = employee.getEmail();
        form.experienceYears = employee.getExperienceYears();
        form.baseSalary = employee.getBaseSalary();
        form.departmentId = employee.getDepartment() == null ? null : employee.getDepartment().getId();
        switch (employee) {
            case SocialMediaManager smm -> {
                form.platform = smm.getPlatform();
                form.followersCount = smm.getFollowersCount();
            }
            case ContentCreator creator -> {
                form.contentType = creator.getContentType();
                form.weeklyVideos = creator.getWeeklyVideos();
            }
            case Targetologist target -> {
                form.adBudget = target.getAdBudget();
                form.conversionRate = target.getConversionRate();
            }
            default -> { }
        }
        return form;
    }

    public Employee toEmployee() {
        Employee employee = EmployeeFactory.create(role);
        employee.setFullName(fullName);
        employee.setEmail(email);
        employee.setPassword(password);
        employee.setExperienceYears(experienceYears);
        employee.setBaseSalary(baseSalary);
        if (departmentId != null) {
            Department department = new Department();
            department.setId(departmentId);
            employee.setDepartment(department);
        }
        switch (employee) {
            case SocialMediaManager smm -> {
                smm.setPlatform(platform);
                smm.setFollowersCount(followersCount);
            }
            case ContentCreator creator -> {
                creator.setContentType(contentType);
                creator.setWeeklyVideos(weeklyVideos);
            }
            case Targetologist target -> {
                target.setAdBudget(adBudget);
                target.setConversionRate(conversionRate);
            }
            default -> { }
        }
        return employee;
    }

    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public int getExperienceYears() { return experienceYears; }
    public void setExperienceYears(int experienceYears) { this.experienceYears = experienceYears; }
    public double getBaseSalary() { return baseSalary; }
    public void setBaseSalary(double baseSalary) { this.baseSalary = baseSalary; }
    public Long getDepartmentId() { return departmentId; }
    public void setDepartmentId(Long departmentId) { this.departmentId = departmentId; }
    public String getPlatform() { return platform; }
    public void setPlatform(String platform) { this.platform = platform; }
    public int getFollowersCount() { return followersCount; }
    public void setFollowersCount(int followersCount) { this.followersCount = followersCount; }
    public String getContentType() { return contentType; }
    public void setContentType(String contentType) { this.contentType = contentType; }
    public int getWeeklyVideos() { return weeklyVideos; }
    public void setWeeklyVideos(int weeklyVideos) { this.weeklyVideos = weeklyVideos; }
    public double getAdBudget() { return adBudget; }
    public void setAdBudget(double adBudget) { this.adBudget = adBudget; }
    public double getConversionRate() { return conversionRate; }
    public void setConversionRate(double conversionRate) { this.conversionRate = conversionRate; }
}
