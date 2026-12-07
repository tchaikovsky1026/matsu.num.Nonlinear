/*
 * Copyright © 2026 Matsuura Y.
 * 
 * This software is released under the MIT License.
 * http://opensource.org/licenses/mit-license.php
 */

package matsu.num.nonlinear.rootfinding;

import org.junit.experimental.runners.Enclosed;
import org.junit.runner.RunWith;

/**
 * {@link BisectionRootFinder} のテスト.
 */
@RunWith(Enclosed.class)
final class DekkerBasedRootFinderTest {

    public static final class RootFinding extends BracketingRootFinderTest.RootFinding {

        @Override
        BracketingRootFinder rootFinder() {
            return DekkerBasedRootFinder.instance();
        }
    }
}
