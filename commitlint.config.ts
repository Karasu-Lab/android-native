import type { UserConfig } from '@commitlint/types';

const config: UserConfig = {
  extends: ['@commitlint/config-conventional'],
  rules: {
    'type-enum': [2, 'always', ['feat', 'chore', 'fix', 'refactor', 'revert', 'style', 'docs']],
    'scope-empty': [2, 'always'],
  },
};

export default config;
