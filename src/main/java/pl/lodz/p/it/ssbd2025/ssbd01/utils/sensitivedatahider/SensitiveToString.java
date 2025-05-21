package pl.lodz.p.it.ssbd2025.ssbd01.utils.sensitivedatahider;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.RecordComponent;

public interface SensitiveToString {

    default String sensitiveToString() throws InvocationTargetException, IllegalAccessException {
        Class<?> clazz = this.getClass();

        if (!clazz.isRecord()) {
            throw new IllegalStateException("This method works only with records.");
        }

        var result = new java.util.HashMap<String, String>();
        for (RecordComponent component : clazz.getRecordComponents()) {
            Object value = component.getAccessor().invoke(this);
            String fieldValue;

            if (component.isAnnotationPresent(Sensitive.class)) {
                fieldValue = "*****-***";
            } else {
                fieldValue = (value != null) ? value.toString() : "null";
            }

            result.put(component.getName(), fieldValue);
        }

        return result.toString();
    }
}
