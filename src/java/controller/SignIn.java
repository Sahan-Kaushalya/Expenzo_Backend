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
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import model.Util;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.criterion.Restrictions;

@WebServlet(name = "SignIn", urlPatterns = {"/SignIn"})
public class SignIn extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Gson gson = new Gson();
        JsonObject requestJsonObject = gson.fromJson(request.getReader(), JsonObject.class);
        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", false);

        String email = requestJsonObject.get("email").getAsString();
        String password = requestJsonObject.get("password").getAsString();

        if (email.isEmpty()) {
            responseObject.addProperty("title", "Email Required");
            responseObject.addProperty("message", "Email cannot be empty.");
            
        } else if (!Util.isEmailValid(email)) {
            responseObject.addProperty("title", "Invalid Email");
            responseObject.addProperty("message", "Enter a valid email address.");
            
        } else if (password.isEmpty()) {
            responseObject.addProperty("title", "Password Required");
            responseObject.addProperty("message", "Password cannot be empty.");
            
        } else if (!Util.isPasswordValid(password)) {
            responseObject.addProperty("title", "Weak Password");
            responseObject.addProperty("message", "The password must contain at least uppercase, lowercase, number, special character and be minimum eight characters long!");
            
        } else {
            Session s = HibernateUtil.getSessionFactory().openSession();
            Criteria c1 = s.createCriteria(User.class);
            c1.add(Restrictions.eq("email", email));
            c1.add(Restrictions.eq("password", password)); 
            User user = (User) c1.uniqueResult();

            if (user == null) {
                responseObject.addProperty("title", "Invalid Credentials");
                responseObject.addProperty("message", "Email or password is incorrect!");
                
            } else {
                user.setPassword(""); 
                
                responseObject.add("loggedUser", gson.toJsonTree(user));
                responseObject.addProperty("status", true);

            }
            s.close();
        }
        String toJson = gson.toJson(responseObject);
        response.setContentType("application/json");
        response.getWriter().write(toJson);
    }

}
