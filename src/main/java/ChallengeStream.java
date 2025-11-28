
/* (C)2024 */
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

import mocks.CallCostObject;
import mocks.CallSummary;
import mocks.CardWinner;
import mocks.TotalSummary;

public class ChallengeStream {

    final private double INTERNATIONAL_FEE_PER_MINUTE = 7.56;
    final private double INTERNATIONAL_FEE_PER_ADDITIONAL_MINUTE = 3.03;
    final private double NATIONAL_FEE_PER_MINUTE = 1.20;
    final private double NATIONAL_FEE_PER_ADDITIONAL_MINUTE = 0.48;
    final private double LOCAL_FEE_PER_MINUTE = 0.2;
    final private Integer BASE_MINUTES_FEE = 3;
    final private String NATIONAL_CALL = "National";
    final private String INTERNATIONAL_CALL = "International";
    final private String LOCAL_CALL = "Local";
    final private String INVALID_CALL = "Not Valid type";

    /**
     * One stack containing five numbered cards from 0-9 are given to both players.
     * Calculate which hand has winning number.
     * The winning number is calculated by which hard produces the highest two-digit
     * number.
     *
     * calculateWinningHand([2, 5, 2, 6, 9], [3, 7, 3, 1, 2]) ➞ true
     * P1 can make the number 96
     * P2 can make the number 73
     * P1 win the round since 96 > 73
     *
     * The function must return which player hand is the winner and the two-digit
     * number produced. The solution must contain streams.
     *
     * @param player1 hand, player2 hand
     */
    public CardWinner calculateWinningHand(List<Integer> player1, List<Integer> player2) {
        Integer player1Highest = Integer.parseInt(getHigestTwoDigit(player1));
        Integer player2Highest = Integer.parseInt(getHigestTwoDigit(player2));
        String winnerName = "";

        if (player1Highest.equals(player2Highest)) {
            winnerName = "TIE";
        } else
            winnerName = player1Highest > player2Highest ? "P1" : "P2";

        Integer winnerNumber = player1Highest > player2Highest ? player1Highest : player2Highest;

        return new CardWinner(winnerName, winnerNumber);
    }

    /**
     * Design a solution to calculate what to pay for a set of phone calls. The
     * function must receive an
     * array of objects that will contain the identifier, type and duration
     * attributes. For the type attribute,
     * the only valid values are: National, International and Local
     *
     * The criteria for calculating the cost of each call is as follows:
     *
     * International: first 3 minutes $ 7.56 -> $ 3.03 for each additional minute
     * National: first 3 minutes $ 1.20 -> $ 0.48 per additional minute
     * Local: $ 0.2 per minute.
     *
     * The function must return the total calls, the details of each call (the
     * detail received + the cost of the call)
     * and the total to pay taking into account all calls. The solution must be done
     * only using streams.
     *
     * @param {Call[]} calls - Call's information to be processed
     *
     * @returns {CallsResponse} - Processed information
     */
    public TotalSummary calculateCost(List<CallCostObject> costObjectList) {
        // YOUR CODE HERE...
        List<String> VALID_TYPES = Arrays.asList("National", "International", "Local");
        List<CallSummary> calls = new ArrayList<>();

        costObjectList.stream()
                .filter(c -> VALID_TYPES.contains(c.getType()))
                .forEach(callCostObject -> {
                    Double callCost = 0.0;
                    switch (callCostObject.getType()) {
                        case NATIONAL_CALL:
                            callCost = calculateCallTotalFee(callCostObject, NATIONAL_FEE_PER_MINUTE,
                                    NATIONAL_FEE_PER_ADDITIONAL_MINUTE, BASE_MINUTES_FEE);
                            break;
                        case INTERNATIONAL_CALL:
                            callCost = calculateCallTotalFee(callCostObject, INTERNATIONAL_FEE_PER_MINUTE,
                                    INTERNATIONAL_FEE_PER_ADDITIONAL_MINUTE, BASE_MINUTES_FEE);
                            break;
                        case LOCAL_CALL:
                            callCost = calculateCallTotalFee(callCostObject, LOCAL_FEE_PER_MINUTE, 0.0, 0);
                            break;
                        default:
                            break;
                    }

                    calls.add(new CallSummary(callCostObject, callCost));
                });

        double totalCost = calls.stream()
                .mapToDouble(CallSummary::getTotalCost)
                .sum();
        return new TotalSummary(calls, calls.size(), totalCost);
    }

    private String getHigestTwoDigit(List<Integer> list) {
        return list.stream()
                .filter(n -> n <= 9)
                .sorted(Comparator.reverseOrder())
                .limit(2)
                .map(n -> Integer.toString(n))
                .collect(Collectors.joining());
    }

    private double calculateCallTotalFee(CallCostObject callCostObject, Double feeByMinute, Double additionalFee,
            Integer baseFee) {

        Integer baseFeeMinutes = (baseFee > 0 && callCostObject.getDuration() >= baseFee) ? baseFee
                : callCostObject.getDuration();
        Integer totalAdditionalMinutes = baseFeeMinutes != callCostObject.getDuration()
                ? callCostObject.getDuration() - baseFeeMinutes
                : 0;

        return baseFeeMinutes * feeByMinute + totalAdditionalMinutes * additionalFee;
    }
}
