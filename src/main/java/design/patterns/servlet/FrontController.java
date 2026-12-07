package design.patterns.servlet;

import design.patterns.dal.CreateDBandTables;
import design.patterns.dal.IGenericDao;
import design.patterns.entities.User;
import design.patterns.ioc.DependencyInjection;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/FrontController")
public class FrontController extends HttpServlet {
	private static final long serialVersionUID = 1L;

	protected void doGet(HttpServletRequest request, HttpServletResponse response) {
		route(request, response);
	}

	protected void doPost(HttpServletRequest request, HttpServletResponse response) {
		route(request, response);
	}

	@SuppressWarnings("unchecked")
	private void route(HttpServletRequest request, HttpServletResponse response) {

		System.out.println("route running");
		try {
			CreateDBandTables.createDBAndTables();
			IGenericDao<User, Long> userDao = (IGenericDao<User, Long>) DependencyInjection.instance.inject("dao.class");
			//userDao.add(new User.UserBuilder().firstName("micky").build());
			//User u = (User) userDao.findById(User.class, 1L);
			//List<User> u = (List<User>) userDao.findByKeyword(User.class, "firstName", "John");
			//userDao.updateById(new User.UserBuilder().firstName("Allal").lastName("El fassi").address("marjane").build(), 1L);
			//userDao.update(new User.UserBuilder().userId(1L).firstName("Allal").lastName("El fassi").address("marjane route case").build());
			//userDao.patch(new User.UserBuilder().userId(1L).username("alevi").build());
			//userDao.patchById(new User.UserBuilder().username("alevico").build(), 1L);
			//response.getWriter().write("User updated successfully \n");
			userDao.deleteById(User.class, 5L);
			response.getWriter().write(""+userDao.getAll(User.class));

		} catch (Exception e) {
			e.printStackTrace();
		}
	}

}
