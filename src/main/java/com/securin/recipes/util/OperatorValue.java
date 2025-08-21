package com.securin.recipes.util;

public class OperatorValue {
    public enum Op { LT, LTE, GT, GTE, EQ }

    private final Op op;
    private final Double value;

    public OperatorValue(Op op, Double value) {
        this.op = op;
        this.value = value;
    }

    public Op getOp() { return op; }
    public Double getValue() { return value; }

    public static OperatorValue parse(String input) {
        if (input == null || input.isEmpty()) return null;
        String s = input.trim().replaceAll("\\s+", "");
        String operator = "";
        if (s.startsWith(">=")) operator = ">=";
        else if (s.startsWith("<=")) operator = "<=";
        else if (s.startsWith(">")) operator = ">";
        else if (s.startsWith("<")) operator = "<";
        else if (s.startsWith("=")) operator = "=";
        else operator = "=";
        String numPart = s.substring(operator.length());
        try {
            double v = Double.parseDouble(numPart);
            switch (operator) {
                case ">=": return new OperatorValue(Op.GTE, v);
                case "<=": return new OperatorValue(Op.LTE, v);
                case ">": return new OperatorValue(Op.GT, v);
                case "<": return new OperatorValue(Op.LT, v);
                default: return new OperatorValue(Op.EQ, v);
            }
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public String toSql(String column) {
        String opStr = switch (op) {
            case LT -> "<";
            case LTE -> "<=";
            case GT -> ">";
            case GTE -> ">=";
            case EQ -> "=";
        };
        return column + " " + opStr + " :" + column.replaceAll("[^a-zA-Z]", "") + "Param";
    }
}
