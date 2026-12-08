package net.neoforged.neoforge.transfer.transaction;

import java.util.ArrayList;
import java.util.List;

/**
 * 简化版事务：所有修改立即生效，但会登记回滚动作。
 * <ul>
 *     <li>commit 时，根事务执行提交回调，子事务把回调交给父事务；</li>
 *     <li>close 时若未 commit，则逆序执行回滚动作，从而实现 simulate 语义。</li>
 * </ul>
 * 这是 Fabric 移植的兼容实现，不保证与 NeoForge 的位级语义一致。
 */
public final class Transaction implements TransactionContext, AutoCloseable {
    private final Transaction parent;
    private final List<Runnable> rollbackActions = new ArrayList<>();
    private final List<Runnable> commitActions = new ArrayList<>();
    private boolean committed;

    private Transaction(Transaction parent) {
        this.parent = parent;
    }

    public static Transaction openRoot() {
        return new Transaction(null);
    }

    public static Transaction open(TransactionContext parent) {
        return new Transaction(parent instanceof Transaction transaction ? transaction : null);
    }

    public void commit() {
        if (committed) {
            return;
        }
        committed = true;
        if (parent != null) {
            parent.rollbackActions.addAll(rollbackActions);
            parent.commitActions.addAll(commitActions);
        } else {
            for (Runnable action : commitActions) {
                action.run();
            }
        }
        rollbackActions.clear();
        commitActions.clear();
    }

    public void rollback() {
        for (int i = rollbackActions.size() - 1; i >= 0; i--) {
            rollbackActions.get(i).run();
        }
        rollbackActions.clear();
        commitActions.clear();
    }

    @Override
    public void close() {
        if (!committed) {
            rollback();
        }
    }

    /**
     * 登记一个回滚动作；若事务已提交则忽略。
     */
    public void addRollback(Runnable action) {
        if (!committed) {
            rollbackActions.add(action);
        }
    }

    public void addCommit(Runnable action) {
        if (!committed) {
            commitActions.add(action);
        }
    }

    public static void addRollback(TransactionContext context, Runnable action) {
        if (context instanceof Transaction transaction) {
            transaction.addRollback(action);
        }
    }

    public static void addCommit(TransactionContext context, Runnable action) {
        if (context instanceof Transaction transaction) {
            transaction.addCommit(action);
        } else {
            action.run();
        }
    }
}
