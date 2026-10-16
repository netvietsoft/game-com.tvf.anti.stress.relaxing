export interface NextAiBackendConfig {
  appName: string;
  packageId: string;
  version: string;
  portRangeMin: number;
  portRangeMax: number;
  preferredPort: number;
  sqliteBinaryPath: string;
  dbFilePath: string;
  schemaFilePath: string;
  admobTestKeys: {
    appId: string;
    banner: string;
    interstitial: string;
    rewarded: string;
    nativeAdvanced: string;
    appOpen: string;
  };
}

import * as path from 'path';

export const CONFIG: NextAiBackendConfig = {
  appName: 'NextAI Calm & Relax: Mini Games & ASMR Toys',
  packageId: 'com.nextai.technology.calmrelax',
  version: '1.0.0',
  portRangeMin: 1000,
  portRangeMax: 10000,
  preferredPort: 4585,
  sqliteBinaryPath: 'E:\\Decompiler\\tools\\sqlite\\sqlite3.exe',
  dbFilePath: path.resolve(__dirname, '../data/nextai_calm_relax.db'),
  schemaFilePath: path.resolve(__dirname, '../schema/relational_and_olap_schema.sql'),
  admobTestKeys: {
    appId: 'ca-app-pub-3940256099942544~3347511713',
    banner: 'ca-app-pub-3940256099942544/6300978111',
    interstitial: 'ca-app-pub-3940256099942544/1033173712',
    rewarded: 'ca-app-pub-3940256099942544/5224354917',
    nativeAdvanced: 'ca-app-pub-3940256099942544/2247696110',
    appOpen: 'ca-app-pub-3940256099942544/9257395921'
  }
};
