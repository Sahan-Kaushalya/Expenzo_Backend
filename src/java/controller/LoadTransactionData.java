package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import dto.CardData;
import dto.HomeData;
import hibernate.HibernateUtil;
import hibernate.Transaction;
import hibernate.User;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.criterion.Order;
import org.hibernate.criterion.Restrictions;

@WebServlet(name = "LoadTransactionData", urlPatterns = {"/LoadTransactionData"})
public class LoadTransactionData extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String email = request.getParameter("email"); 
        String monthParam = request.getParameter("month"); 

        Gson gson = new Gson();
        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", false);

        if (email == null || email.isEmpty()) {
            responseObject.addProperty("message", "User cannot be found!");
        } else {
            Session s = HibernateUtil.getSessionFactory().openSession();
            try {

                Criteria c1 = s.createCriteria(User.class);
                c1.add(Restrictions.eq("email", email));
                User user = (User) c1.uniqueResult();

                if (user == null) {
                    responseObject.addProperty("message", "User cannot be found!");
                } else {

                    Calendar cal = Calendar.getInstance();
                    Date startDate = null;
                    Date endDate = cal.getTime();

                    if ("thisMonth".equalsIgnoreCase(monthParam)) {
                        cal.set(Calendar.DAY_OF_MONTH, 1);
                        startDate = cal.getTime();
                    } else if ("lastMonth".equalsIgnoreCase(monthParam)) {
                        cal.add(Calendar.MONTH, -1);
                        cal.set(Calendar.DAY_OF_MONTH, 1);
                        startDate = cal.getTime();
                        cal.set(Calendar.DAY_OF_MONTH, cal.getActualMaximum(Calendar.DAY_OF_MONTH));
                        endDate = cal.getTime();
                    } else if ("last3Months".equalsIgnoreCase(monthParam)) {
                        cal.add(Calendar.MONTH, -3);
                        startDate = cal.getTime();
                    } else {
                        cal.set(Calendar.DAY_OF_MONTH, 1);
                        startDate = cal.getTime();
                    }

                    Criteria c2 = s.createCriteria(Transaction.class);
                    c2.add(Restrictions.eq("user", user));
                    c2.add(Restrictions.between("date", startDate, endDate));
                    c2.addOrder(Order.desc("created_at"));              
                    List<Transaction> transactions = c2.list();

                    double totalIncome = 0;
                    double totalExpenses = 0;

                    for (Transaction tr : transactions) {
                        if (tr.getCategory().getTypes().getId() == 1) { 
                            totalIncome += tr.getAmount();
                        } else { 
                            totalExpenses += tr.getAmount();
                        }
                    }

                    List<HomeData> homeDataList = new ArrayList<>();
                    for (Transaction tr : transactions) {
                        HomeData hd = new HomeData();
                        hd.setId(tr.getId());
                        hd.setType(tr.getCategory().getTypes().getName());
                        hd.setAmount(String.valueOf(tr.getAmount()));
                        hd.setCategory(tr.getCategory().getName());
                        hd.setDate(new SimpleDateFormat("yyyy-MM-dd").format(tr.getDate()));
                        hd.setNote(tr.getNote());
                        homeDataList.add(hd);
                    }

                    CardData cardData = new CardData();
                    cardData.setBudget(totalIncome);
                    cardData.setExpenses(totalExpenses);
                    cardData.setRemaining(totalIncome - totalExpenses);

                    responseObject.addProperty("status", true);
                    responseObject.add("homeDataList", gson.toJsonTree(homeDataList));
                    responseObject.add("cardData", gson.toJsonTree(cardData));
                }

            } catch (Exception e) {
                e.printStackTrace();
                responseObject.addProperty("message", "Error loading data");
            } finally {
                s.close();
            }
        }

        response.setContentType("application/json");
        response.getWriter().write(gson.toJson(responseObject));
    }
}
