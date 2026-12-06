package design.patterns.utils;

import java.lang.reflect.Field;

import design.patterns.dal.Persistable;

public class ReflectionSqlUtils {
	
	public static Object getIdValue(Persistable o) {
		try {
			Field idField = null;
			for (Field field : o.getClass().getDeclaredFields()) {
				if (field.getName().equals(MapUtils.getKeyByValue(o.columns(), o.idColumn()))) {
					idField = field;
					break;
				}
			}
			return idField.get(o);
		} catch (IllegalArgumentException | IllegalAccessException e) {
			e.printStackTrace();
			return null;
		}
	}

	public static Object getColumnValue(Persistable o, String columnName) {
		try {
			Field field = o.getClass().getDeclaredField(MapUtils.getKeyByValue(o.columns(), columnName));
			return field.get(o);
		} catch (NoSuchFieldException | IllegalArgumentException | IllegalAccessException e) {
			e.printStackTrace();
			return null;
		}
	}

}
