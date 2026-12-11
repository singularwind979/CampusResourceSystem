package com.zhaoyuyang.crs.util;

import com.zhaoyuyang.crs.entity.CampusResource;
import com.zhaoyuyang.crs.entity.User;
import com.zhaoyuyang.crs.enums.ResourceStatus;
import com.zhaoyuyang.crs.enums.ResourceType;
import com.zhaoyuyang.crs.enums.UserRole;
import org.junit.Test;

import java.time.LocalDateTime;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class ObjectReflectUtilTest {

    private static class AllNullBean {
        private String first;
        private String second;
    }

    @Test
    public void objectToStringOfNullIsEmpty() {
        assertEquals("", ObjectReflectUtil.objectToString(null));
    }

    @Test
    public void objectToStringOfNativeUsesToString() {
        assertEquals("hello", ObjectReflectUtil.objectToString("hello"));
        assertEquals("42", ObjectReflectUtil.objectToString(42));
    }

    @Test
    public void objectToStringOfBeanListsReadableFields() {
        CampusResource resource = new CampusResource(1, "room", ResourceType.CLASSROOM,
                ResourceStatus.AVAILABLE, "b1", "d1");
        String text = ObjectReflectUtil.objectToString(resource);
        assertTrue(text.startsWith("CampusResource{"));
        assertTrue(text.contains("name=room"));
        assertTrue(text.contains("status=AVAILABLE"));
        assertTrue(text.contains("location=b1"));
    }

    @Test
    public void copyPropertiesCopiesMatchingFields() {
        CampusResource source = new CampusResource(7, "lab", ResourceType.LAB,
                ResourceStatus.OCCUPIED, "b2", "d2");
        CampusResource target = ObjectReflectUtil.copyProperties(source, CampusResource.class);
        assertNotNull(target);
        assertEquals(7, target.getId());
        assertEquals("lab", target.getName());
        assertEquals(ResourceType.LAB, target.getType());
        assertEquals(ResourceStatus.OCCUPIED, target.getStatus());
        assertEquals("b2", target.getLocation());
    }

    @Test
    public void copyPropertiesWithNullSourceReturnsNull() {
        assertNull(ObjectReflectUtil.copyProperties(null, CampusResource.class));
    }

    @Test
    public void isAllFieldNullTrueWhenAllReferenceFieldsNull() {
        assertTrue(ObjectReflectUtil.isAllFieldNull(new AllNullBean()));
    }

    @Test
    public void isAllFieldNullFalseWhenPrimitiveOrNonNullFieldPresent() {
        assertFalse(ObjectReflectUtil.isAllFieldNull(new User()));
        assertFalse(ObjectReflectUtil.isAllFieldNull(
                new User(1, "a", "b", UserRole.ADMIN, LocalDateTime.now())));
    }

    @Test
    public void isAllFieldNullOfNullIsTrue() {
        assertTrue(ObjectReflectUtil.isAllFieldNull(null));
    }
}