package design.patterns.ioc;

import design.patterns.utils.ConfigReader;

import java.util.logging.Level;
import java.util.logging.Logger;
//import java.util.ServiceLoader;

public enum DependencyInjection {
	instance;

	private Object obj;

	private DependencyInjection() {
	}

	public Object inject(String config) {
		// idao = (IGenericDao)
		// IGenericDao.class.getClassLoader().loadClass(ConfigReader.getConfigClassName()).newInstance();

		try {
			obj = Class.forName(ConfigReader.getConfigProperty(config))
					.getDeclaredConstructor().newInstance();
		} catch (Exception ex) {
			Logger.getLogger(DependencyInjection.class.getName()).log(Level.SEVERE, null, ex);
		}

		return obj;
	}
	
}
