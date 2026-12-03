# BipedCats

Paper 26.3（Java 25）用のプラグインです。自然に湧く猫のうち、初期設定で10万匹に1匹が二足で歩きます。リソースパックは不要です。

## 導入

[Releases](https://github.com/EmeraldREX/BipedCats/releases/latest) から JAR をダウンロードし、Paper サーバーの `plugins/` に入れて起動します。出現率は `plugins/BipedCats/config.yml` の `one-in` で変更できます。たとえば `one-in: 50` は50匹に1匹、`one-in: 0` は新規出現を無効にします。

## 動作確認

ゲーム内で OP として `/bipedcats test` を実行すると、その場に二足歩行の猫が1匹出現します。自然スポーンの確率設定に関係なく、見た目と歩行を確認できます。

## ビルドと配布

Java 25 と Gradle 9.2.1 で `gradle build` を実行すると、`build/libs/` に JAR ができます。GitHub Actions は `main` への push と pull request をビルドします。バージョンと一致する `vX.Y.Z` タグを push すると、ビルドした JAR を GitHub Releases に公開します。
