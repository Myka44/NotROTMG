package com.notrotmg.server.interprator;

import com.notrotmg.server.AuthoritativeGameWorld;

public abstract class AbstractExpression {
    public abstract Object interpret(AuthoritativeGameWorld world);
}