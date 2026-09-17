/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.HibernateUtil;
import hibernate.User;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Date;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import model.Util;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.criterion.Restrictions;

/**
 *
 * @author Welcome
 */
@WebServlet(name = "SignUp", urlPatterns = {"/SignUp"})
public class SignUp extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Gson gson = new Gson();
        JsonObject requestJsonObject = gson.fromJson(request.getReader(), JsonObject.class);
        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", false);

        System.out.println("Hello");

        String fname = requestJsonObject.get("fname").getAsString();
        String lname = requestJsonObject.get("lname").getAsString();
        String username = requestJsonObject.get("username").getAsString();
        String email = requestJsonObject.get("email").getAsString();
        String password = requestJsonObject.get("password").getAsString().trim();
        String confirmPassword = requestJsonObject.get("cpassword").getAsString().trim();

        if (fname.isEmpty()) {
            responseObject.addProperty("title", "First Name Required");
            responseObject.addProperty("message", "First name cannot be empty.");

        } else if (lname.isEmpty()) {
            responseObject.addProperty("title", "Last Name Required");
            responseObject.addProperty("message", "Last name cannot be empty.");

        } else if (username.isEmpty()) {
            responseObject.addProperty("title", "Username is Required");
            responseObject.addProperty("message", "Username cannot be empty.");

        } else if (email.isEmpty()) {
            responseObject.addProperty("title", "Email Required");
            responseObject.addProperty("message", "Email address cannot be empty.");

        } else if (!Util.isEmailValid(email)) {
            responseObject.addProperty("title", "Invalid Email Format");
            responseObject.addProperty("message", "Please enter a valid email address.");

        } else if (password.isEmpty()) {
            responseObject.addProperty("title", "Password Required");
            responseObject.addProperty("message", "Password cannot be empty.");

        } else if (!Util.isPasswordValid(password)) {
            responseObject.addProperty("title", "Weak Password");
            responseObject.addProperty("message", "The password must contains at least uppercase, lowecase,"
                    + " number, special character and to be minimum eight characters long!");

        } else if (confirmPassword.isEmpty()) {
            responseObject.addProperty("title", "Confirm Password Required");
            responseObject.addProperty("message", "Confirm Password cannot be empty.");

        } else if (!password.equals(confirmPassword)) {
            responseObject.addProperty("title", "Password Mismatch");
            responseObject.addProperty("message", "Password and Confirm Password do not match!");

        } else {

            Session session = HibernateUtil.getSessionFactory().openSession();

            Criteria criteria = session.createCriteria(User.class);
            criteria.add(Restrictions.eq("email", email));

            if (!criteria.list().isEmpty()) {
                responseObject.addProperty("title", "Email Already Exists");
                responseObject.addProperty("message", "An account with this email address already exists. Please use another email or log in.");

            } else {
                User u = new User();
                u.setFirstName(fname);
                u.setLastName(lname);
                u.setUsername(username);
                u.setEmail(email);
                u.setPassword(confirmPassword);
                u.setCreated_at(new Date());
                u.setUserType("Basic");

                session.save(u);
                session.beginTransaction().commit();
                responseObject.addProperty("status", true);
                System.out.println("okay");
            }
        
        }
        String responseText = gson.toJson(responseObject);
        response.setContentType("application/json");
        response.getWriter().write(responseText);
    }

}
