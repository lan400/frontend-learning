import net from 'node:net';
import { spawnSync } from 'node:child_process';
import { datasourceUrl } from './e2e-env.mjs';

function fail(message) {
  console.error(`[e2e] ${message}`);
  process.exit(1);
}

function checkCommand(command, args) {
  const result = spawnSync(command, args, {
    encoding: 'utf8',
    stdio: 'pipe',
  });

  // Some sandboxed environments surface a benign EPERM on spawn even when the
  // command actually ran and exited successfully.
  const hasBenignSpawnError = result.status === 0 && result.error?.code === 'EPERM';

  if ((!hasBenignSpawnError && result.error) || result.status !== 0) {
    fail(`缺少运行前提：${command} ${args.join(' ')} 无法执行`);
  }
}

function parseMysqlJdbcUrl(url) {
  const match = url.match(/^jdbc:mysql:\/\/([^/:?]+)(?::(\d+))?\/([^?]+)/);
  if (!match) {
    return null;
  }

  return {
    host: match[1],
    port: Number(match[2] || 3306),
    database: match[3],
  };
}

async function checkPort(host, port, label) {
  await new Promise((resolve, reject) => {
    const socket = net.createConnection({ host, port });

    const timeout = setTimeout(() => {
      socket.destroy();
      reject(new Error(`${label} 连接超时`));
    }, 2000);

    socket.once('connect', () => {
      clearTimeout(timeout);
      socket.end();
      resolve();
    });

    socket.once('error', (error) => {
      clearTimeout(timeout);
      reject(error);
    });
  });
}

checkCommand('java', ['-version']);
checkCommand('mvn', ['-version']);

const mysqlConfig = parseMysqlJdbcUrl(datasourceUrl);
if (!mysqlConfig) {
  fail(`无法解析 MySQL 地址：${datasourceUrl}`);
}

try {
  await checkPort(
    mysqlConfig.host,
    mysqlConfig.port,
    `MySQL(${mysqlConfig.host}:${mysqlConfig.port}/${mysqlConfig.database})`,
  );
} catch (error) {
  fail(
    `无法连接到 MySQL(${mysqlConfig.host}:${mysqlConfig.port}/${mysqlConfig.database})，请先启动数据库或覆盖 SPRING_DATASOURCE_* 环境变量`,
  );
}

console.log('[e2e] 环境预检通过');
