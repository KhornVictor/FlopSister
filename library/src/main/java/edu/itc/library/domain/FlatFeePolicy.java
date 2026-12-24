package edu.itc.library.domain;

public class FlatFeePolicy extends FeePolicy {

    private final Money flatAmount;
    private final Money maximumFee;

    public FlatFeePolicy(
            String currency,
            Money flatAmount,
            Money maximumFee) {

        super(currency);

        if (flatAmount == null || maximumFee == null) {
            throw new IllegalArgumentException("Fee values are required");
        }

        this.flatAmount = flatAmount;
        this.maximumFee = maximumFee;
    }

    @Override
    protected Money fee(int daysLate) {
        return flatAmount;
    }

    @Override
    protected Money cap() {
        return maximumFee;
    }
}
