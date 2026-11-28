# Changelog

## [4.3.0-grounds.16](https://github.com/groundsgg/buildsystem/compare/v4.2.1-grounds.16...v4.3.0-grounds.16) (2026-11-28)


### Features

* **buildsystem:** report dialogue derive diagnostics ([eaa0943](https://github.com/groundsgg/buildsystem/commit/eaa094399e6538861e7d54cbbe66143983d4b573))
* **buildsystem:** report dialogue validation for map uploads ([b442338](https://github.com/groundsgg/buildsystem/commit/b442338c86f3cab85ea420d9490ccb52c42e023c))


### Bug Fixes

* **buildsystem:** distinguish static story validation in player feedback ([bdca124](https://github.com/groundsgg/buildsystem/commit/bdca1244343d76f98b52a7ffdb34ab005a00e5d8))

## [4.2.1-grounds.16](https://github.com/groundsgg/buildsystem/compare/v4.2.0-grounds.16...v4.2.1-grounds.16) (2026-11-11)


### Bug Fixes

* **maps:** report LOD preparation in push feedback and status ([#45](https://github.com/groundsgg/buildsystem/issues/45)) ([7b17307](https://github.com/groundsgg/buildsystem/commit/7b17307030b79d3c45a5f0d9984f32d0fede423a))

## [4.2.0-grounds.16](https://github.com/groundsgg/buildsystem/compare/v4.1.1-grounds.16...v4.2.0-grounds.16) (2026-11-09)


### Features

* **catalog:** include the Paper manifest registration runtime ([#41](https://github.com/groundsgg/buildsystem/issues/41)) ([bb586c8](https://github.com/groundsgg/buildsystem/commit/bb586c8da69c1e622e800e98811eb2838e97bba4))
* **grounds:** browse the registry and pull a version from chat ([#43](https://github.com/groundsgg/buildsystem/issues/43)) ([5c2cac7](https://github.com/groundsgg/buildsystem/commit/5c2cac7ad98260961adb9ab122a5eb075fcc263e))
* **grounds:** show map publication and lighting progress ([c1ac32d](https://github.com/groundsgg/buildsystem/commit/c1ac32d131c487abee566cd1594025f168f005f6))
* **grounds:** sync the build server's working copy to the registry ([#42](https://github.com/groundsgg/buildsystem/issues/42)) ([46d2937](https://github.com/groundsgg/buildsystem/commit/46d2937e9db741fa26cac5962feeca61d07a71ce))


### Bug Fixes

* **build:** resolve dependencies through the runner mirror in Docker builds ([#39](https://github.com/groundsgg/buildsystem/issues/39)) ([ef77de2](https://github.com/groundsgg/buildsystem/commit/ef77de241a95f2066a4980656a1b37c8d4fe41c6))

## [4.1.1-grounds.16](https://github.com/groundsgg/buildsystem/compare/v4.1.0-grounds.16...v4.1.1-grounds.16) (2026-10-13)


### Bug Fixes

* exclude derived map manifest from archives ([#37](https://github.com/groundsgg/buildsystem/issues/37)) ([ae04a4e](https://github.com/groundsgg/buildsystem/commit/ae04a4ecf9a296407c7b6ee44329e8aa76d182fe))

## [4.1.0-grounds.16](https://github.com/groundsgg/buildsystem/compare/v4.0.0-grounds.16...v4.1.0-grounds.16) (2026-10-12)


### Features

* **grounds-maps:** add /map import from an https URL ([#29](https://github.com/groundsgg/buildsystem/issues/29)) ([efcbc3a](https://github.com/groundsgg/buildsystem/commit/efcbc3a88b04e97c8841eaa23fb6fc28896c466f))
* **grounds-maps:** add /map pull from registry pins and versions ([#26](https://github.com/groundsgg/buildsystem/issues/26)) ([2eb0086](https://github.com/groundsgg/buildsystem/commit/2eb00860f5a50367386a3ac272a84e1243f426fa))
* **grounds-maps:** set the import allowlist from the environment ([#32](https://github.com/groundsgg/buildsystem/issues/32)) ([e564bc1](https://github.com/groundsgg/buildsystem/commit/e564bc12ad4542f3ce9dd5c9e11b6fc497eb362d))
* **maps:** block pushes with dirty scenes ([#28](https://github.com/groundsgg/buildsystem/issues/28)) ([7c85294](https://github.com/groundsgg/buildsystem/commit/7c85294eac51ac41e47e43d83adac2e491f40623))
* **maps:** wait for registry derivation ([#27](https://github.com/groundsgg/buildsystem/issues/27)) ([0d07b97](https://github.com/groundsgg/buildsystem/commit/0d07b97570574c5fde37270273b2649718431d7a))
* **permissions:** install Paper permissions runtime ([#24](https://github.com/groundsgg/buildsystem/issues/24)) ([060a128](https://github.com/groundsgg/buildsystem/commit/060a128955b7a2ced2ba9e9755c7b6c5055c0b07))
* publish a buildserver image ([#22](https://github.com/groundsgg/buildsystem/issues/22)) ([b72ac9b](https://github.com/groundsgg/buildsystem/commit/b72ac9bd9290039b1806619bb0d4a69de00c1a73))
* require a valid spawn before publishing a lobby ([#21](https://github.com/groundsgg/buildsystem/issues/21)) ([bb4ff0f](https://github.com/groundsgg/buildsystem/commit/bb4ff0fcb610a8a2a729dd4627e84d17f5c6a62d))


### Bug Fixes

* **deps:** update XSeries to 14.0.0 for Minecraft 26.3 ([#34](https://github.com/groundsgg/buildsystem/issues/34)) ([1f989c4](https://github.com/groundsgg/buildsystem/commit/1f989c48b58283dccddb351e230a3ca1800d58aa))
