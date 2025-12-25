package com.ruleengine.action;

import com.ruleengine.action.executor.LogActionExecutor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Action Factory Test
 * 
 * @author Rule Engine Team
 * @version 1.0.0
 */
public class ActionFactoryTest {

    private ActionFactory actionFactory;

    @BeforeEach
    public void setUp() {
        Map<String, ActionExecutor> executors = new HashMap<>();
        executors.put("LOG", new LogActionExecutor());
        actionFactory = new ActionFactory(executors);
    }

    @Test
    public void testCreateExecutor_Log() {
        ActionExecutor executor = actionFactory.createExecutor("LOG");
        assertNotNull(executor);
        assertEquals("LOG", executor.getActionType());
    }

    @Test
    public void testCreateExecutor_UnsupportedType() {
        assertThrows(Exception.class, () -> actionFactory.createExecutor("UNSUPPORTED"));
    }

    @Test
    public void testIsSupported() {
        assertTrue(actionFactory.isSupported("LOG"));
        assertFalse(actionFactory.isSupported("UNSUPPORTED"));
    }

    @Test
    public void testGetSupportedActionTypes() {
        String[] types = actionFactory.getSupportedActionTypes();
        assertNotNull(types);
        assertTrue(types.length >= 1);
    }

    @Test
    public void testRegisterExecutor() {
        ActionExecutor newExecutor = new LogActionExecutor();
        actionFactory.registerExecutor("NEW_TYPE", newExecutor);
        assertTrue(actionFactory.isSupported("NEW_TYPE"));
        assertSame(newExecutor, actionFactory.createExecutor("NEW_TYPE"));
    }
}
