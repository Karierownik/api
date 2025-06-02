package pl.lodz.p.it.ssbd2025.ssbd01.unit.entities;

import org.junit.jupiter.api.Test;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.AbstractEntity;

import static org.junit.jupiter.api.Assertions.*;

class AbstractEntityVersionTest {

    static class TestEntityA extends AbstractEntity {}
    static class TestEntityB extends AbstractEntity {}

    private void setVersion(AbstractEntity entity, Long version) {
        try {
            java.lang.reflect.Field versionField = AbstractEntity.class.getDeclaredField("version");
            versionField.setAccessible(true);
            versionField.set(entity, version);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void shouldReturnTrueWhenComparingSameObject() {
        TestEntityA entity = new TestEntityA();
        setVersion(entity, 1L);
        assertTrue(entity.equalsVersion(entity));
    }

    @Test
    void shouldReturnTrueWhenComparingDifferentObjectsOfSameClassWithSameVersion() {
        TestEntityA e1 = new TestEntityA();
        TestEntityA e2 = new TestEntityA();
        setVersion(e1, 2L);
        setVersion(e2, 2L);
        assertTrue(e1.equalsVersion(e2));
    }

    @Test
    void shouldReturnFalseWhenComparingDifferentObjectsOfSameClassWithDifferentVersion() {
        TestEntityA e1 = new TestEntityA();
        TestEntityA e2 = new TestEntityA();
        setVersion(e1, 3L);
        setVersion(e2, 4L);
        assertFalse(e1.equalsVersion(e2));
    }

    @Test
    void shouldReturnFalseWhenComparingObjectsOfDifferentClassesWithSameVersion() {
        TestEntityA a = new TestEntityA();
        TestEntityB b = new TestEntityB();
        setVersion(a, 5L);
        setVersion(b, 5L);
        assertFalse(a.equalsVersion(b));
        assertFalse(b.equalsVersion(a));
    }

    @Test
    void shouldReturnFalseWhenComparingWithNull() {
        TestEntityA entity = new TestEntityA();
        setVersion(entity, 1L);
        assertFalse(entity.equalsVersion((AbstractEntity) null));
    }
}