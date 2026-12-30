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
import hibernate.Category;
import hibernate.Transaction;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.Date;
import org.hibernate.criterion.Restrictions;

/**
 *
 * @author Welcome
 */
@WebServlet(name = "saveData", urlPatterns = {"/saveData"})
public class saveData extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Gson gson = new Gson();
        JsonObject requestJsonObject = gson.fromJson(request.getReader(), JsonObject.class);
        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", false);

        String amount = requestJsonObject.get("amount").getAsString();
        String category = requestJsonObject.get("category").getAsString();
        String note = requestJsonObject.get("note").getAsString();
        String date = requestJsonObject.get("date").getAsString();
        String email = requestJsonObject.get("email").getAsString();

        if (email.isEmpty()) {
            responseObject.addProperty("message", "User cannot Find !");

        } else if (Integer.parseInt(category) == 0) {
            responseObject.addProperty("message", "Please select a valid Type!");

        } else if (amount.isEmpty()) {
            responseObject.addProperty("message", "Amount cannot be empty!");

        } else if (!Util.isDouble(amount)) {
            responseObject.addProperty("message", "Amount must be a valid number!");

        } else if (note.isEmpty()) {
            responseObject.addProperty("message", "Note cannot be empty!");

        } else if (date.isEmpty()) {
            responseObject.addProperty("message", "Date cannot be empty!");

        } else {
            Session s = HibernateUtil.getSessionFactory().openSession();
            Criteria c1 = s.createCriteria(User.class);
            c1.add(Restrictions.eq("email", email));
            User user = (User) c1.uniqueResult();

            Category catype = (Category) s.load(Category.class, Integer.valueOf(category));

            if (user == null) {
                responseObject.addProperty("message", "Invalid User");
            } else {
                try {
                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
                    Date updateDate = sdf.parse(date);

                    Transaction tr = new Transaction();
                    tr.setAmount(Double.valueOf(amount));
                    tr.setNote(note);
                    tr.setDate(updateDate);
                    tr.setCategory(catype);
                    tr.setUser(user);
                    tr.setCreated_at(new Date());

                    s.save(tr);
                    s.beginTransaction().commit();

                    responseObject.addProperty("status", true);

                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            s.close();

        }
        String responseText = gson.toJson(responseObject);
        response.setContentType("application/json");
        response.getWriter().write(responseText);

    }
}
