/*
 * Copyright © 2026 Matsuura Y.
 * 
 * This software is released under the MIT License.
 * http://opensource.org/licenses/mit-license.php
 */

package matsu.num.nonlinear.rootfinding;

import static java.lang.Double.*;
import static java.lang.Math.*;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.function.DoubleUnaryOperator;

import org.junit.Ignore;
import org.junit.Test;

/**
 * {@link BracketingRootFinder} の実装のテストのための抽象クラスを提供する.
 * 
 * <p>
 * このトップレベルのクラスはインスタンス化不可能である. <br>
 * メンバークラスを継承し, 必要なメソッドをオーバーライドすることで, JUnit 自動テストが実行される.
 * </p>
 * 
 * @author Matsuura Y.
 */
@Ignore
final class BracketingRootFinderTest {

    private BracketingRootFinderTest() {
        // インスタンス化不可
        throw new AssertionError();
    }

    /**
     * {@link BracketingRootFinder#solve} のテストを行う.
     * 
     * <p>
     * 継承をして抽象メソッド {@link #additionalFixtures()} をオーバーライドすればよい.
     * </p>
     */
    @Ignore
    static abstract class RootFinding {

        /** 唯一のコンストラクタ. */
        RootFinding() {
            super();
        }

        @Test
        public void test_Fixtureに対して検証を実行する() {
            BracketingRootFinder rootFinder = rootFinder();

            List<Fixture> fixtures = new ArrayList<>(baseFixtures());
            fixtures.addAll(Objects.requireNonNull(additionalFixtures()));

            for (Fixture f : fixtures) {
                try {
                    DoubleUnaryOperator func = f.func();
                    double lower = f.lower();
                    double upper = f.upper();
                    double root = rootFinder.solve(func, lower, upper, 0d);

                    double lowerValue = func.applyAsDouble(lower);
                    double upperValue = func.applyAsDouble(upper);
                    double scale = abs(lowerValue) + abs(upperValue);
                    double rootValue = func.applyAsDouble(root);
                    double epsR = 1E-10;

                    if (abs(rootValue) > epsR * (1d + scale)) {
                        throw new AssertionError(
                                root + "is not root: case " + f);
                    }
                } catch (Exception e) {
                    throw new AssertionError("exception is thrown: case " + f, e);
                }
            }
        }

        /**
         * テストで使う追加の Fixture の集合を返す.
         * 
         * @implSpec
         *               基底クラス ({@link BracketingRootFinderTest.RootFinding})
         *               では, 空を返す. <br>
         *               オーバーライドすることで, テストケースを追加できる. <br>
         *               null を返してはいけない.
         */
        Collection<Fixture> additionalFixtures() {
            return Collections.emptyList();
        }

        /** テストする {@link BracketingRootFinder} を返す. */
        abstract BracketingRootFinder rootFinder();

        /**
         * 基本となる検証ケースを返す.
         * 
         * <p>
         * 追加のケースは, {@link #additionalFixtures()} をサブクラスでオーバーライドして返すようにする.
         * </p>
         * 
         * @return ケース
         */
        final Collection<Fixture> baseFixtures() {

            List<Fixture> list = new ArrayList<>();
            list.addAll(increasingFuncFixtures());
            list.addAll(decreasingFuncFixtures());

            return list;
        }

        /** 増加関数でのパターン. */
        private List<Fixture> increasingFuncFixtures() {
            List<Fixture> list = new ArrayList<>();

            DoubleUnaryOperator func = x -> 2 * x - 1;
            String funcStr = "2x-1";

            // 通常のパターン
            list.add(new Fixture(func, funcStr, 0, 2));
            // 上端が解
            list.add(new Fixture(func, funcStr, 0, 0.5));
            // 下端が解
            list.add(new Fixture(func, funcStr, 0.5, 2));
            // 狭区間
            list.add(new Fixture(func, funcStr, 0.5 - 1E-15, 0.5 + 1E-15));
            // 広区間
            list.add(new Fixture(func, funcStr, -MAX_VALUE, MAX_VALUE));

            return list;
        }

        /** 減少関数でのパターン. */
        private List<Fixture> decreasingFuncFixtures() {
            List<Fixture> list = new ArrayList<>();

            DoubleUnaryOperator func = x -> -2 * x - 1;
            String funcStr = "-2x-1";

            // 通常のパターン
            list.add(new Fixture(func, funcStr, -1, 0));
            // 上端が解
            list.add(new Fixture(func, funcStr, -1, -0.5));
            // 下端が解
            list.add(new Fixture(func, funcStr, -0.5, 0));
            // 狭区間
            list.add(new Fixture(func, funcStr, -0.5 - 1E-15, -0.5 + 1E-15));
            // 広区間
            list.add(new Fixture(func, funcStr, -MAX_VALUE, MAX_VALUE));

            return list;
        }
    }

    /**
     * {@link RootFinding} クラスの Fixture. <br>
     * 1個のユースケースを扱う.
     * 
     * <p>
     * 求根の対象関数と, 初期区間 (下限, 上限) から構成される. <br>
     * 求められた解の周辺の関数値を評価し, 求められた値がおおよそ正しいかを検出する. <br>
     * 検出の安定性のために, {@code func} の数値オーダーが 1 であることが望ましい. <br>
     * {@code funcStr} は関数の文字列表現である.
     * </p>
     */
    static record Fixture(
            DoubleUnaryOperator func, String funcStr, double lower, double upper) {

        /** 唯一のコンストラクタ, 引数チェックは行わない. */
        Fixture {
        }

        @Override
        public final String toString() {
            return "[func=%s, lower=%s, upper=%s]"
                    .formatted(funcStr, lower, upper);
        }
    }
}
