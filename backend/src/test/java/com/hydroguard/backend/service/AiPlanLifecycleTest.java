package com.hydroguard.backend.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hydroguard.backend.dto.ai.AiIrrigationPlanSummaryResponse;
import com.hydroguard.backend.entity.AiIrrigationPlan;
import com.hydroguard.backend.entity.Customer;
import com.hydroguard.backend.entity.Farm;
import com.hydroguard.backend.enums.AiPlanStatus;
import com.hydroguard.backend.enums.Role;
import com.hydroguard.backend.exception.ResourceNotFoundException;
import com.hydroguard.backend.repository.AiIrrigationPlanRepository;
import com.hydroguard.backend.repository.FarmRepository;
import com.hydroguard.backend.security.CustomUserDetails;
import com.hydroguard.backend.service.impl.AiPlanAuthorizationServiceImpl;
import com.hydroguard.backend.service.impl.AiPlanDecisionServiceImpl;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AiPlanLifecycleTest {

    @AfterEach
    void clearAuthentication() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void ownerCanListPlansAndPlanIdIsMapped() {
        Customer customer = customer(7L);
        Farm farm = new Farm();
        farm.setId(12L);
        farm.setCustomer(customer);
        AiIrrigationPlan plan = plan(44L, farm, AiPlanStatus.PENDING_APPROVAL);

        FarmRepository farms = mock(FarmRepository.class);
        AiIrrigationPlanRepository plans = mock(AiIrrigationPlanRepository.class);
        when(farms.findById(12L)).thenReturn(Optional.of(farm));
        when(plans.findByFarmId(12L)).thenReturn(List.of(plan));
        authenticate(customer);

        AiPlanAuthorizationService authorization =
                new AiPlanAuthorizationServiceImpl(farms, plans);
        AiPlanResponseMapper mapper = new AiPlanResponseMapper(new ObjectMapper());

        List<AiIrrigationPlan> result = authorization.getOwnedPlans(12L);
        AiIrrigationPlanSummaryResponse response =
                mapper.toResponse(result.get(0));

        assertEquals(44L, response.getPlanId());
        assertEquals(AiPlanStatus.PENDING_APPROVAL, response.getStatus());
    }

    @Test
    void nonOwnerCannotAccessFarmPlans() {
        Customer owner = customer(7L);
        Customer other = customer(8L);
        Farm farm = new Farm();
        farm.setId(12L);
        farm.setCustomer(owner);

        FarmRepository farms = mock(FarmRepository.class);
        AiIrrigationPlanRepository plans = mock(AiIrrigationPlanRepository.class);
        when(farms.findById(12L)).thenReturn(Optional.of(farm));
        authenticate(other);

        AiPlanAuthorizationService authorization =
                new AiPlanAuthorizationServiceImpl(farms, plans);

        assertThrows(
                ResourceNotFoundException.class,
                () -> authorization.getOwnedPlans(12L)
        );
        verify(plans, never()).findByFarmId(anyLong());
    }

    @Test
    void ownerCanApprovePendingPlanButInvalidTransitionIsRejected() {
        Customer customer = customer(7L);
        Farm farm = new Farm();
        farm.setId(12L);
        farm.setCustomer(customer);
        AiIrrigationPlan pending =
                plan(44L, farm, AiPlanStatus.PENDING_APPROVAL);
        AiIrrigationPlan completed =
                plan(45L, farm, AiPlanStatus.COMPLETED);

        FarmRepository farms = mock(FarmRepository.class);
        AiIrrigationPlanRepository plans = mock(AiIrrigationPlanRepository.class);
        when(farms.findById(12L)).thenReturn(Optional.of(farm));
        when(plans.findById(44L)).thenReturn(Optional.of(pending));
        when(plans.findById(45L)).thenReturn(Optional.of(completed));
        when(plans.save(pending)).thenReturn(pending);
        authenticate(customer);

        AiPlanAuthorizationService authorization =
                new AiPlanAuthorizationServiceImpl(farms, plans);
        AiPlanDecisionService decision =
                new AiPlanDecisionServiceImpl(plans, authorization);

        assertEquals(
                AiPlanStatus.APPROVED,
                decision.approvePlan(44L).getStatus()
        );
        assertThrows(
                IllegalStateException.class,
                () -> decision.approvePlan(45L)
        );
    }

    private static Customer customer(Long id) {
        Customer customer = new Customer();
        customer.setId(id);
        customer.setPhone(String.valueOf(id));
        customer.setPassword("password");
        customer.setRole(Role.CUSTOMER);
        customer.setEnabled(true);
        return customer;
    }

    private static AiIrrigationPlan plan(
            Long id,
            Farm farm,
            AiPlanStatus status
    ) {
        AiIrrigationPlan plan = new AiIrrigationPlan();
        plan.setId(id);
        plan.setFarm(farm);
        plan.setStatus(status);
        plan.setShouldIrrigate(false);
        plan.setRecommendedDurationMinutes(0);
        plan.setConfidence(0.8);
        return plan;
    }

    private static void authenticate(Customer customer) {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        new CustomUserDetails(customer),
                        null
                )
        );
    }
}
