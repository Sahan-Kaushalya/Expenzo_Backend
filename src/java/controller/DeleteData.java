package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.HibernateUtil;
import hibernate.User;
import java.io.IOException;
import java.io.PrintWriter;
import java.text.DecimalFormat;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import model.PayHere;
import model.Util;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.criterion.Restrictions;
import hibernate.Transaction;

/**
 *
 * @author Welcome
 */
@WebServlet(name = "DeleteData", urlPatterns = {"/DeleteData"})
public class DeleteData extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Gson gson = new Gson();
        JsonObject requestJson = gson.fromJson(request.getReader(), JsonObject.class);
        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", false);

        try {

            Session session = HibernateUtil.getSessionFactory().openSession();

            String email = requestJson.get("email").getAsString();
            int transactionId = requestJson.get("id").getAsInt();

            Criteria userCriteria = session.createCriteria(User.class);
            userCriteria.add(Restrictions.eq("email", email));
            User user = (User) userCriteria.uniqueResult();

            if (user == null) {
                responseObject.addProperty("title", "User Not Found");
                responseObject.addProperty("message", "No user found with this email.");
            } else {

                Criteria txCriteria = session.createCriteria(Transaction.class);
                txCriteria.add(Restrictions.eq("id", transactionId));
                txCriteria.add(Restrictions.eq("user", user));
                Transaction tx = (Transaction) txCriteria.uniqueResult();

                if (tx == null) {
                    responseObject.addProperty("title", "Transaction Not Found");
                    responseObject.addProperty("message", "No transaction found with this ID.");
                } else {
                    session.delete(tx);
                    session.beginTransaction().commit();

                    responseObject.addProperty("status", true);
                    responseObject.addProperty("title", "Deleted");
                    responseObject.addProperty("message", "Transaction deleted successfully.");
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
            responseObject.addProperty("title", "Error");
            responseObject.addProperty("message", "Something went wrong while deleting the transaction.");
        }

        response.setContentType("application/json");
        response.getWriter().write(gson.toJson(responseObject));
    }
}
