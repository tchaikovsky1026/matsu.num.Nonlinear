/*
 * Copyright © 2026 Matsuura Y.
 * 
 * This software is released under the MIT License.
 * http://opensource.org/licenses/mit-license.php
 */

package matsu.num.nonlinear.rootfinding;

import static matsu.num.nonlinear.rootfinding.BracketingRootFinderHelper.*;
import static org.hamcrest.MatcherAssert.*;
import static org.hamcrest.Matchers.*;

import org.junit.BeforeClass;
import org.junit.experimental.runners.Enclosed;
import org.junit.experimental.theories.DataPoints;
import org.junit.experimental.theories.Theories;
import org.junit.experimental.theories.Theory;
import org.junit.runner.RunWith;

/**
 * {@link BracketingRootFinderHelper} のテスト.
 */
@RunWith(Enclosed.class)
final class BracketingRootFinderHelperTest {

    @RunWith(Theories.class)
    public static class 異符号の判定テスト {

        private static record Fixture(double f1, double f2, boolean oppositeSigns) {
        }

        @DataPoints
        public static Fixture[] fixtures;

        @BeforeClass
        public static void before_fixtureの用意() {
            fixtures = new Fixture[] {
                    new Fixture(1d, -0d, true),
                    new Fixture(1d, 0d, false),
                    new Fixture(-1d, 0d, true),
                    new Fixture(-1d, -0d, false),
                    new Fixture(Double.NEGATIVE_INFINITY, -0d, false),
                    new Fixture(Double.POSITIVE_INFINITY, -0d, true),
            };
        }

        @Theory
        public void test_異符号判定を検証する(Fixture fixture) {
            assertThat(
                    isOppositeSigns(fixture.f1(), fixture.f2()),
                    is(fixture.oppositeSigns()));
        }
    }
}
