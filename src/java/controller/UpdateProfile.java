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
@WebServlet(name = "UpdateProfile", urlPatterns = {"/UpdateProfile"})
public class UpdateProfile extends HttpServlet {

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

        } else {
            Session session = HibernateUtil.getSessionFactory().openSession();

            Criteria criteria = session.createCriteria(User.class);
            criteria.add(Restrictions.eq("email", email));

            User existingUser = (User) criteria.uniqueResult();

            if (existingUser == null) {
                responseObject.addProperty("title", "User Not Found");
                responseObject.addProperty("message", "No account found for this email address.");

            } else {

                existingUser.setFirstName(fname);
                existingUser.setLastName(lname);
                existingUser.setUsername(username);

                session.update(existingUser);
                session.beginTransaction().commit();
                responseObject.addProperty("status", true);
                responseObject.add("loggedUser", gson.toJsonTree(existingUser));
                System.out.println("okay");
            }
            session.close();
        }
        String responseText = gson.toJson(responseObject);
        response.setContentType("application/json");
        response.getWriter().write(responseText);
    }

}
