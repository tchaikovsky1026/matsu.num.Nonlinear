/*
 * Copyright © 2026 Matsuura Y.
 * 
 * This software is released under the MIT License.
 * http://opensource.org/licenses/mit-license.php
 */

/**
 * 方程式の求解を扱うパッケージ.
 * 
 * <p>
 * {@link matsu.num.nonlinear.rootfinding.BracketingRootFinder}
 * はブラケット法による1変数関数の求根を行う基底インターフェースである. <br>
 * その実装がこのパッケージ内で用意されており,
 * 例えば次のようにインスタンスを取得する.
 * </p>
 * 
 * <pre>
 * // 二分法を実行するインスタンスを取得する
 * BracketingRootFinder rootFinder = BisectionRootFinder.instance();
 * </pre>
 */
package matsu.num.nonlinear.rootfinding;
