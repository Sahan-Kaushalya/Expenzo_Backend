
package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.Category;
import hibernate.HibernateUtil;
import hibernate.MainType;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.criterion.Restrictions;

/**
 *
 * @author Welcome
 */
@WebServlet(name = "LoadCategoryData", urlPatterns = {"/LoadCategoryData"})
public class LoadCategoryData extends HttpServlet {

    public final static int INCOME_TYPE = 1;
    public final static int EXPENSES_TYPE = 2;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        SessionFactory sf = HibernateUtil.getSessionFactory();
        Session s = sf.openSession();

        MainType income = (MainType) s.get(MainType.class, INCOME_TYPE);
        MainType expenses = (MainType) s.get(MainType.class, EXPENSES_TYPE);

        Criteria c1 = s.createCriteria(Category.class);
        c1.add(Restrictions.eq("types", income));
        List<Category> incomeList = c1.list();
        for (Category category : incomeList) {
            category.setTypes(null);
        }

        Criteria c2 = s.createCriteria(Category.class);
        c2.add(Restrictions.eq("types", expenses));
        List<Category> expensesList = c2.list();
        for (Category category : expensesList) {
            category.setTypes(null);
        }

        Gson gson = new Gson();
        JsonObject responseObject = new JsonObject();
        responseObject.add("incomeList", gson.toJsonTree(incomeList));
        responseObject.add("expensesList", gson.toJsonTree(expensesList));
        String toJson = gson.toJson(responseObject);
        response.setContentType("application/json");
        response.getWriter().write(toJson);
        s.close();
    }

}
