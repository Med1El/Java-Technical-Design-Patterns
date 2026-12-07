package design.patterns.dal;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import design.patterns.utils.ReflectionSqlUtils;

public class GenericDaoImpl<T extends Persistable, U> implements IGenericDao<T, U> {

	private Connection connection = DbConnection.getConnection();

	@Override
	public boolean add(T o) {
		int numFields = o.getClass().getDeclaredFields().length;
		StringBuilder sql = new StringBuilder("INSERT INTO " + o.tableName() + " (");
		for (int i = 0; i < numFields; i++) {
			sql.append(o.columns().get(o.getClass().getDeclaredFields()[i].getName()) + ", ");
		}
		sql.deleteCharAt(sql.length() - 2);
		sql.append(") VALUES (" + "?, ".repeat(numFields - 1) + "?)");

		try (PreparedStatement statement = connection.prepareStatement(sql.toString())) {

			for (int i = 0; i < numFields; i++) {
				statement.setObject(i + 1, o.getClass().getDeclaredFields()[i].get(o));
			}
			// System.out.println(statement.toString());
			statement.executeUpdate();
			return true;
		} catch (SQLException | IllegalAccessException e) {
			e.printStackTrace();
			return false;
		}
	}

	@Override
	public T findById(Class<T> c, U id) {
		T t = null;
		try {
			t = (T) c.getDeclaredConstructor().newInstance();
		} catch (InstantiationException | IllegalAccessException | IllegalArgumentException | InvocationTargetException
				| NoSuchMethodException e) {
			e.printStackTrace();
			throw new IllegalStateException("Cannot create " + c.getName(), e);
		}

		try (PreparedStatement statement = connection
				.prepareStatement("SELECT * FROM " + t.tableName() + " WHERE " + t.idColumn() + " = ?")) {
			statement.setObject(1, id);
			try (ResultSet resultSet = statement.executeQuery()) {
				if (resultSet.next()) {
					T entity = (T) c.getDeclaredConstructor().newInstance();
					for (Field field : c.getDeclaredFields()) {
						String sqlColumn = t.columns().get(field.getName());
						if (sqlColumn != null) {
							field.set(entity, resultSet.getObject(sqlColumn));
						}
					}
					return entity;
				} else {
					return null;
				}
			}
		} catch (SQLException | InstantiationException | IllegalAccessException | InvocationTargetException
				| NoSuchMethodException e) {
			e.printStackTrace();
			return null;
		}
	}

	@Override
	public List<T> findByKeyword(Class<T> c, String param, String value) {
		T t = null;
		try {
			t = (T) c.getDeclaredConstructor().newInstance();
		} catch (InstantiationException | IllegalAccessException | InvocationTargetException
				| NoSuchMethodException e) {
			e.printStackTrace();
			throw new IllegalStateException("Cannot create " + c.getName(), e);
		}
		boolean paramFound = false;
		String columnName = "";
		for (String s : t.columns().keySet()) {
			if (s.equals(param)) {
				paramFound = true;
				columnName = t.columns().get(param);
				break;
			}
		}
		if (!paramFound) {
			throw new IllegalArgumentException("Parameter " + param + " not found in class " + c.getName());
		}

		try (PreparedStatement statement = connection
				.prepareStatement("SELECT * FROM " + t.tableName() + " WHERE " + columnName + " = ?")) {
			statement.setObject(1, value);
			try (ResultSet resultSet = statement.executeQuery()) {
				List<T> list = new ArrayList<>();
				while (resultSet.next()) {
					T entity = (T) c.getDeclaredConstructor().newInstance();
					for (Field field : c.getDeclaredFields()) {
						String sqlColumn = t.columns().get(field.getName());
						if (sqlColumn != null) {
							field.set(entity, resultSet.getObject(sqlColumn));
						}
					}
					list.add(entity);
				}
				return list;
			}
		} catch (SQLException | InstantiationException | IllegalAccessException | IllegalArgumentException
				| InvocationTargetException | NoSuchMethodException e) {
			e.printStackTrace();
			return null;
		}
	}

	@Override
	public boolean update(T o) {
		StringBuilder sql = new StringBuilder("UPDATE " + o.tableName() + " SET");
		for (int i = 0; i < o.getClass().getDeclaredFields().length; i++) {
			if (o.columns().get(o.getClass().getDeclaredFields()[i].getName()).equals(o.idColumn()))
				continue;
			sql.append(" " + o.columns().get(o.getClass().getDeclaredFields()[i].getName())).append(" = ?,");
		}
		sql.deleteCharAt(sql.length() - 1);
		sql.append(" WHERE " + o.idColumn() + " = ?");
		try (PreparedStatement statement = connection.prepareStatement(sql.toString())) {
			int j = 1;
			for (int i = 0; i < o.getClass().getDeclaredFields().length; i++) {
				if (o.columns().get(o.getClass().getDeclaredFields()[i].getName()).equals(o.idColumn()))
					continue;
				statement.setObject(j++, o.getClass().getDeclaredFields()[i].get(o));
			}
			statement.setObject(j, ReflectionSqlUtils.getIdValue(o));
			statement.executeUpdate();
			return true;
		} catch (SQLException | IllegalArgumentException | IllegalAccessException e) {
			e.printStackTrace();
			return false;
		}
	}

	@Override
	public boolean updateById(T o, U id) {
		StringBuilder sql = new StringBuilder("UPDATE " + o.tableName() + " SET");
		for (int i = 0; i < o.getClass().getDeclaredFields().length; i++) {
			if (o.columns().get(o.getClass().getDeclaredFields()[i].getName()).equals(o.idColumn()))
				continue;
			sql.append(" " + o.columns().get(o.getClass().getDeclaredFields()[i].getName())).append(" = ?,");
		}
		sql.deleteCharAt(sql.length() - 1);
		sql.append(" WHERE " + o.idColumn() + " = ?");
		try (PreparedStatement statement = connection.prepareStatement(sql.toString())) {
			int j = 1;
			for (int i = 0; i < o.getClass().getDeclaredFields().length; i++) {
				if (o.columns().get(o.getClass().getDeclaredFields()[i].getName()).equals(o.idColumn()))
					continue;
				statement.setObject(j++, o.getClass().getDeclaredFields()[i].get(o));
			}
			statement.setObject(j, id);
			statement.executeUpdate();
			return true;
		} catch (SQLException | IllegalArgumentException | IllegalAccessException e) {
			e.printStackTrace();
			return false;
		}
	}

	@Override
	public boolean patch(T o) {
		StringBuilder sql = new StringBuilder("UPDATE " + o.tableName() + " SET");
		int parameterIndex = 1;

		try {
			for (int i = 0; i < o.getClass().getDeclaredFields().length; i++) {
				if (o.getClass().getDeclaredFields()[i].get(o) == null) {
					continue;
				}
				sql.append(" " + o.columns().get(o.getClass().getDeclaredFields()[i].getName())).append(" = ?,");
				parameterIndex++;
			}
		} catch (IllegalArgumentException | IllegalAccessException e) {
			e.printStackTrace();
		}
		if (parameterIndex == 1) {
			return false;
		}
		sql.deleteCharAt(sql.length() - 1);
		sql.append(" WHERE " + o.idColumn() + " = ?");
		try (PreparedStatement statement = connection.prepareStatement(sql.toString())) {
			parameterIndex = 1;
			for (int i = 0; i < o.getClass().getDeclaredFields().length; i++) {
				if (o.getClass().getDeclaredFields()[i].get(o) == null) {
					continue;
				}
				statement.setObject(parameterIndex++, o.getClass().getDeclaredFields()[i].get(o));
			}
			statement.setObject(parameterIndex, ReflectionSqlUtils.getIdValue(o));
			statement.executeUpdate();
			return true;
		} catch (SQLException | IllegalAccessException e) {
			e.printStackTrace();
			return false;
		}
	}

	@Override
	public boolean patchById(T o, U id) {
		StringBuilder sql = new StringBuilder("UPDATE " + o.tableName() + " SET");
		int parameterIndex = 1;
		try {
			for (int i = 0; i < o.getClass().getDeclaredFields().length; i++) {
				if (o.getClass().getDeclaredFields()[i].get(o) == null) {
					continue;
				}
				sql.append(" " + o.columns().get(o.getClass().getDeclaredFields()[i].getName())).append(" = ?,");
				parameterIndex++;
			}
		} catch (IllegalArgumentException | IllegalAccessException e) {
			e.printStackTrace();
		}
		if (parameterIndex == 1) {
			return false;
		}
		sql.deleteCharAt(sql.length() - 1);
		sql.append(" WHERE " + o.idColumn() + " = ?");
		try (PreparedStatement statement = connection.prepareStatement(sql.toString())) {
			parameterIndex = 1;
			for (int i = 0; i < o.getClass().getDeclaredFields().length; i++) {
				if (o.getClass().getDeclaredFields()[i].get(o) == null) {
					continue;
				}
				statement.setObject(parameterIndex++, o.getClass().getDeclaredFields()[i].get(o));
			}
			statement.setObject(parameterIndex, id);
			statement.executeUpdate();
			return true;
		} catch (SQLException | IllegalArgumentException | IllegalAccessException e) {
			e.printStackTrace();
			return false;
		}
	}

	@Override
	public boolean delete(T o) {
		try (PreparedStatement statement = connection
				.prepareStatement("DELETE FROM " + o.tableName() + " WHERE " + o.idColumn() + " = ?")) {
			statement.setObject(1, ReflectionSqlUtils.getIdValue(o));
			statement.executeUpdate();
			return true;
		} catch (SQLException | IllegalArgumentException e) {
			e.printStackTrace();
			return false;
		}
	}

	@SuppressWarnings("unchecked")
	@Override
	public boolean deleteById(Class<T> c, U id) {
		try {
			Object o = c.getDeclaredConstructor().newInstance();

			try (PreparedStatement statement = connection
					.prepareStatement("DELETE FROM " + ((T) o).tableName() + " WHERE " + ((T) o).idColumn() + " = ?")) {
				statement.setObject(1, id);
				statement.executeUpdate();
				return true;
			}
		} catch (SQLException | InstantiationException | IllegalAccessException | InvocationTargetException
				| NoSuchMethodException e) {
			e.printStackTrace();
			return false;
		}
	}

	@Override
	public List<T> getAll(Class<T> c) {
		try {
			T t = (T) c.getDeclaredConstructor().newInstance();
			try (PreparedStatement statement = connection.prepareStatement("SELECT * FROM " + t.tableName());
					ResultSet resultSet = statement.executeQuery()) {
				List<T> list = new java.util.ArrayList<>();
				while (resultSet.next()) {
					T entity = (T) c.getDeclaredConstructor().newInstance();
					for (Field field : c.getDeclaredFields()) {
						String sqlColumn = t.columns().get(field.getName());
						if (sqlColumn != null) {
							field.set(entity, resultSet.getObject(sqlColumn));
						}
					}
					list.add(entity);
				}
				return list;
			}
		} catch (SQLException | InstantiationException | IllegalArgumentException | InvocationTargetException
				| NoSuchMethodException | IllegalAccessException e) {
			e.printStackTrace();
			return null;
		}
	}

}