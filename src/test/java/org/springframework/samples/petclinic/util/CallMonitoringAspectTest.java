package org.springframework.samples.petclinic.util;

import org.aspectj.lang.ProceedingJoinPoint;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CallMonitoringAspectTest {

    @Test
    void shouldMonitorCallsWhenEnabledAndBypassWhenDisabled() throws Throwable {
        CallMonitoringAspect aspect = new CallMonitoringAspect();
        ProceedingJoinPoint joinPoint = mock(ProceedingJoinPoint.class);

        when(joinPoint.toShortString()).thenReturn("execution(repo)");
        when(joinPoint.proceed()).thenReturn("ok");

        assertTrue(aspect.isEnabled());
        assertEquals(0, aspect.getCallCount());
        assertEquals(0L, aspect.getCallTime());

        assertEquals("ok", aspect.invoke(joinPoint));
        assertEquals(1, aspect.getCallCount());
        assertTrue(aspect.getCallTime() >= 0L);

        aspect.reset();
        assertEquals(0, aspect.getCallCount());
        assertEquals(0L, aspect.getCallTime());

        aspect.setEnabled(false);
        assertFalse(aspect.isEnabled());
        assertEquals("ok", aspect.invoke(joinPoint));
        assertEquals(0, aspect.getCallCount());
        verify(joinPoint, times(2)).proceed();
    }
}
