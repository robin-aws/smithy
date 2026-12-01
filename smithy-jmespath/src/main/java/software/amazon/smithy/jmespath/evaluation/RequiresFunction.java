/*
 * Copyright Amazon.com, Inc. or its affiliates. All Rights Reserved.
 * SPDX-License-Identifier: Apache-2.0
 */
package software.amazon.smithy.jmespath.evaluation;

import java.util.List;
import software.amazon.smithy.jmespath.RuntimeType;

/**
 * {@code requires(call, &predicate)} expresses a necessary condition for success on an
 * operation {@code call}: whenever the call is a success (its {@code error} member is
 * null), {@code predicate} must be truthy. On a failed call the requirement is vacuously
 * satisfied.
 *
 * <p>The predicate is an expression reference evaluated lazily against the call, and only
 * when the call succeeded. A failed call never evaluates it, so a predicate that reads
 * success-only state (such as {@code output} or an {@code after} snapshot, or one that
 * would otherwise throw) does not break the vacuously-satisfied case.
 */
class RequiresFunction implements Function {
    @Override
    public String name() {
        return "requires";
    }

    @Override
    public <T> T apply(JmespathRuntime<T> runtime, List<FunctionArgument<T>> arguments) {
        checkArgumentCount(2, arguments);
        T call = arguments.get(0).expectObject();
        FunctionArgument<T> predicate = arguments.get(1);
        predicate.expectExpression();
        T error = runtime.value(call, runtime.createString("error"));
        // On a failed call the requirement is vacuously satisfied, so the predicate is not
        // evaluated. On a successful call it is evaluated lazily against the call.
        if (!runtime.is(error, RuntimeType.NULL)) {
            return runtime.createBoolean(true);
        }
        return runtime.createBoolean(runtime.isTruthy(predicate.evaluateExpression(call)));
    }
}
