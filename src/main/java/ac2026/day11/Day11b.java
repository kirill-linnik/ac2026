package ac2026.day11;

import java.io.IOException;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Queue;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import ac2026.Base;

public class Day11b extends Base {
    private static final Pattern ADD_PATTERN = Pattern.compile("^acc = acc \\+ ([\\-]*\\d+).*");
    private static final Pattern SUBSTRACT_PATTERN = Pattern.compile("^acc = ([\\-]*\\d+) \\- acc.*");
    private static final Pattern CONDITIONAL_PATTERN = Pattern.compile(".* if acc ([<>]{1}) ([\\-]*\\d+)$");

    private enum Operation {
        ADD, SUBSTRACT
    }
    private record Condition(char operator, long value) {}
    private record Instruction(Operation operation, long value, Condition condition) {}
    private record Range(long start, long end) {}

    @Override
    public void solve() throws IOException {
        List<String> lines = readLines("day11/11.txt");
        List<Instruction> instructions = initializeInstructions(lines);
        List<Range> ranges = reverseEngineerInstructions(instructions);

        System.out.println("Ranges total: " + ranges.size());
        System.out.println("Amount of numbers in ranges: " + getAmountOfNumbersInRanges(ranges));
    }

    private Long getAmountOfNumbersInRanges(List<Range> ranges) {   
        long count = 0;
        for (Range range : ranges) {
            count += range.end() - range.start() + 1;
        }
        return count;
    }

    private List<Range> reverseEngineerInstructions(List<Instruction> instructions) {
        List<Range> input = new ArrayList<>();
        input.add(new Range(2026L, 2026L));
        Queue<Range> previousResults = new ArrayDeque<>();

        for (Instruction instruction : instructions.reversed()) {
            previousResults.addAll(input);
            System.out.println("Processing instruction: " + instruction + " with input size: " + input.size());
            input.clear();

            while ( !previousResults.isEmpty() ) {
                Range range = previousResults.poll();

                Condition condition = instruction.condition();
                Operation operation = instruction.operation();
                long operand = instruction.value();
                
                long first = applyOperation(range.start(), operation, operand);
                long last = applyOperation(range.end(), operation, operand);
                long inverseStart = Math.min(first, last);
                long inverseEnd = Math.max(first, last);

                if (condition == null) {
                    input.add(new Range(inverseStart, inverseEnd));
                    continue;
                }

                // The condition tests the input: either the inverse value or the unchanged value.
                long threshold = condition.value();
                if (condition.operator() == '<') {
                    if (inverseStart < threshold) {
                        input.add(new Range(inverseStart, Math.min(inverseEnd, threshold - 1)));
                    }
                    if (range.end() >= threshold) {
                        input.add(new Range(Math.max(range.start(), threshold), range.end()));
                    }
                }
                else {
                    if (inverseEnd > threshold) {
                        input.add(new Range(Math.max(inverseStart, threshold + 1), inverseEnd));
                    }
                    if (range.start() <= threshold) {
                        input.add(new Range(range.start(), Math.min(range.end(), threshold)));
                    }
                }
            }
            mergeRanges(input);
        }

        return input;
    }

    private long applyOperation(long value, Operation operation, long operand) {
        return operation == Operation.ADD ? value - operand : operand - value;
    }

    private void mergeRanges(List<Range> ranges) {
        if (ranges.isEmpty()){
            return;
        }

        ranges.sort(Comparator.comparingLong(Range::start));
        List<Range> merged = new ArrayList<>();
        Range current = ranges.get(0);

        for (int i = 1; i < ranges.size(); i++) {
            Range next = ranges.get(i);
            if (current.end() >= next.start() - 1) {
                current = new Range(current.start(), Math.max(current.end(), next.end()));
            }
            else {
                merged.add(current);
                current = next;
            }
        }
        merged.add(current);

        ranges.clear();
        ranges.addAll(merged);
    }

    private List<Instruction> initializeInstructions(List<String> lines) {
        List<Instruction> instructions = new ArrayList<>();

        for (String line : lines) {
            Condition condition = null;
            Matcher matcher = CONDITIONAL_PATTERN.matcher(line);
            if (matcher.matches()) {
                String operator = matcher.group(1);
                long value = Long.parseLong(matcher.group(2));
                if (operator.equals(">")) {
                    condition = new Condition('>', value);
                }
                else if (operator.equals("<")) {
                    condition = new Condition('<', value);
                }
            }
            matcher = ADD_PATTERN.matcher(line);
            if (matcher.matches()) {
                instructions.add(new Instruction(Operation.ADD, Long.parseLong(matcher.group(1)), condition));
                continue;
            }
            matcher = SUBSTRACT_PATTERN.matcher(line);
            if (matcher.matches()) {
                instructions.add(new Instruction(Operation.SUBSTRACT, Long.parseLong(matcher.group(1)), condition));
                continue;
            }
            throw new IllegalArgumentException("Unrecognized line: " + line);
        }

        return instructions; 
    }

    public static void main(String[] args) throws IOException {
        new Day11b().solve();
    }
}
