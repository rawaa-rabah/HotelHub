package com.hotelhub.pricing;

import com.hotelhub.model.Guest;
import com.hotelhub.model.MembershipLevel;

import java.util.EnumMap;
import java.util.Map;

/**
 * Picks the refund policy that applies to a guest, by membership level.
 */
public class RefundPolicyResolver {

    private final Map<MembershipLevel, RefundPolicy> byLevel = new EnumMap<>(MembershipLevel.class);

    public RefundPolicyResolver() {
        RefundPolicy tiered = new TieredRefundPolicy();
        byLevel.put(MembershipLevel.REGULAR, tiered);
        byLevel.put(MembershipLevel.SILVER, tiered);
        byLevel.put(MembershipLevel.GOLD, new FullRefundPolicy());
    }

    public RefundPolicy forGuest(Guest guest) {
        return byLevel.get(guest.getMembershipLevel());
    }
}
