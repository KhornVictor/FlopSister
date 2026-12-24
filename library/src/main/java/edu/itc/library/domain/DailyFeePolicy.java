package edu.itc.library.domain;

public class DailyFeePolicy extends FeePolicy {

    private final Money dailyRate;
    private final Money maximumFee;

    public DailyFeePolicy(
            String currency,
            Money dailyRate,
            Money maximumFee) {

        super(currency);

        if (dailyRate == null || maximumFee == null) {
            throw new IllegalArgumentException("Fee values are required");
        }

        this.dailyRate = dailyRate;
        this.maximumFee = maximumFee;
    }

    @Override
    protected Money fee(int daysLate) {
        return dailyRate.multiply(daysLate);
    }

    @Override
    protected Money cap() {
        return maximumFee;
    }
}
