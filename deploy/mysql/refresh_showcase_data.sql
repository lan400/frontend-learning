START TRANSACTION;

SET @user_hash = '$2a$10$HS.j31q7NghHiXHjbAHlh.umk2/q7uFLnUv5KcRfg.AmKpgKBRc5a';

DELETE FROM admin_logs;
DELETE FROM likes;
DELETE FROM favorites;
DELETE FROM comments;
DELETE FROM media_files;
DELETE FROM content_tags;
DELETE FROM contents;
DELETE FROM tags;

DELETE FROM users
WHERE username NOT IN ('admin', 'xiaoshen');

ALTER TABLE users AUTO_INCREMENT = 3;
ALTER TABLE tags AUTO_INCREMENT = 1;
ALTER TABLE contents AUTO_INCREMENT = 1;
ALTER TABLE media_files AUTO_INCREMENT = 1;
ALTER TABLE comments AUTO_INCREMENT = 1;
ALTER TABLE likes AUTO_INCREMENT = 1;
ALTER TABLE favorites AUTO_INCREMENT = 1;
ALTER TABLE admin_logs AUTO_INCREMENT = 1;

UPDATE users
SET
  nickname = '小沈',
  avatar_url = 'https://images.unsplash.com/photo-1494790108377-be9c29b29330?auto=format&fit=crop&w=500&q=80',
  bio = '把日常、音乐和沿途的光影慢慢整理成一册线上杂志。'
WHERE username = 'admin';

UPDATE users
SET
  nickname = '林知夏',
  avatar_url = 'https://images.unsplash.com/photo-1438761681033-6461ffad8d80?auto=format&fit=crop&w=500&q=80',
  bio = '住在上海，喜欢在早晨散步、傍晚听唱片，也会为一扇窗停下来。'
WHERE username = 'xiaoshen';

INSERT INTO users (
  created_at,
  updated_at,
  username,
  nickname,
  password,
  avatar_url,
  bio,
  role,
  status
)
VALUES
  (
    NOW() - INTERVAL 80 DAY,
    NOW() - INTERVAL 80 DAY,
    'chenyining',
    '陈以宁',
    @user_hash,
    'https://images.unsplash.com/photo-1544005313-94ddf0286df2?auto=format&fit=crop&w=500&q=80',
    '在杭州工作，习惯把旅行、园林和展览记成简短的手记。',
    'USER',
    'ACTIVE'
  ),
  (
    NOW() - INTERVAL 74 DAY,
    NOW() - INTERVAL 74 DAY,
    'zhoumingchuan',
    '周明川',
    @user_hash,
    'https://images.unsplash.com/photo-1500648767791-00dcc994a43e?auto=format&fit=crop&w=500&q=80',
    '自由摄影师，关心建筑、街道和光线落下来的速度。',
    'USER',
    'ACTIVE'
  ),
  (
    NOW() - INTERVAL 69 DAY,
    NOW() - INTERVAL 69 DAY,
    'songyuebai',
    '宋月白',
    @user_hash,
    'https://images.unsplash.com/photo-1488426862026-3ee34a7d66df?auto=format&fit=crop&w=500&q=80',
    '古典乐爱好者，常在深夜写下听乐笔记和读书边栏。',
    'USER',
    'ACTIVE'
  );

UPDATE categories
SET
  name = '日常片段',
  description = '清晨、夜晚、书桌和窗边的微小心事。',
  sort_order = 1,
  enabled = b'1'
WHERE id = 1;

UPDATE categories
SET
  name = '城市散步',
  description = '街道、园林、湖边与老建筑里的步行观察。',
  sort_order = 2,
  enabled = b'1'
WHERE id = 2;

UPDATE categories
SET
  name = '音乐与阅读',
  description = '古典音乐、书页批注和慢慢听完的一张唱片。',
  sort_order = 3,
  enabled = b'1'
WHERE id = 3;

UPDATE categories
SET
  name = '展览与影像',
  description = '展览观后、影像记录与被光线留住的瞬间。',
  sort_order = 4,
  enabled = b'1'
WHERE id = 4;

SET @admin_id = (SELECT id FROM users WHERE username = 'admin' LIMIT 1);
SET @lin_id = (SELECT id FROM users WHERE username = 'xiaoshen' LIMIT 1);
SET @chen_id = (SELECT id FROM users WHERE username = 'chenyining' LIMIT 1);
SET @zhou_id = (SELECT id FROM users WHERE username = 'zhoumingchuan' LIMIT 1);
SET @song_id = (SELECT id FROM users WHERE username = 'songyuebai' LIMIT 1);

INSERT INTO contents (
  created_at,
  updated_at,
  title,
  summary,
  cover_image,
  html_content,
  plain_text,
  visibility,
  author_id,
  category_id,
  view_count,
  like_count,
  favorite_count,
  comment_count,
  published_at
)
VALUES
  (
    NOW() - INTERVAL 18 DAY,
    NOW() - INTERVAL 18 DAY,
    '夜里把德彪西重新听了一遍，房间就慢了下来',
    '一篇关于夜听《月光》的听感札记，从灯光、窗边和音色谈起，写音乐怎样把房间的节奏慢慢放轻。',
    'https://images.unsplash.com/photo-1511379938547-c1f69419868d?auto=format&fit=crop&w=1400&q=80',
    CONCAT(
      '<p>有些音乐不是用来证明品味的，而是用来把一天慢慢放下的。</p>',
      '<p>最近又把德彪西的《月光》从头听了一遍。它不像很多作品那样急着把情绪推高，反而像有人先替你把灯调暗一点，把窗推开一点，再让声音沿着房间的边缘慢慢走进来。</p>',
      '<p>我很喜欢它前半段那种几乎贴着呼吸行进的感觉。每一个音都不急，像是给夜晚留出了一块柔软的空地。白天那些来不及整理的念头，到这里忽然愿意安静下来，像一封写了一半的信，终于被慢慢折好。</p>',
      '<p>国家大剧院的演出介绍里常会把这类法式作品写得很明亮、很空灵。我自己的感受却更具体一些：它像桌面上一只刚放下的杯子，像书页边缘的一小片阴影，像下楼关门之后，楼道里还没完全散掉的回声。</p>',
      '<p>音乐真正打动人的地方，很多时候不是旋律本身，而是它替生活腾出了新的速度。把《月光》放在夜里听，就会明白慢并不等于空。慢是一种节制，是把纷乱的东西一点点放平，让心重新有地方落脚。</p>',
      '<p>等到最后一个音消失，房间并没有恢复成原来的样子。灯还是那盏灯，窗还是那扇窗，但你知道，自己已经从今天的喧闹里退出来一点了。</p>'
    ),
    '夜里重听德彪西《月光》，感到它真正珍贵的不是浪漫标签，而是它让房间和人的呼吸一起慢下来。音乐像夜风一样把一天的噪音推远，让桌面、灯光、窗边重新有了层次。听完以后，生活没有改变，但心绪被重新安放。',
    'PUBLIC',
    @admin_id,
    3,
    0,
    0,
    0,
    0,
    NOW() - INTERVAL 18 DAY
  ),
  (
    NOW() - INTERVAL 14 DAY,
    NOW() - INTERVAL 14 DAY,
    '西湖边的清晨，比照片里更安静',
    '沿着苏堤和湖岸慢走，写西湖真正动人的不是某一个景点，而是景色被一步一步打开的过程。',
    'https://images.unsplash.com/photo-1506744038136-46273834b3fb?auto=format&fit=crop&w=1400&q=80',
    CONCAT(
      '<p>去西湖最好是在很早的时候，天刚亮，游船还没有完全忙起来，风从湖面上过来，像一层很薄的水汽，贴着人走。</p>',
      '<p>很多人记住西湖，靠的是十景、桥、塔和典故；真正站到湖边，最先记住的却常常是节奏。山在三面围着，城市在另一边退开一点，水面把远近都接住了，于是你会忽然理解，为什么这片景观几百年来总能让诗人、画家和园林营造者不断返回。</p>',
      '<p>我沿着苏堤慢慢走，发现西湖最动人的地方不是哪一个机位最适合拍照，而是视野会随着脚步不断变化。柳树、桥、亭子、远山和堤岸上的人影，都像是被精心安排过，又像完全顺着自然长出来。那种分寸感，是照片很难拍全的。</p>',
      '<p>联合国教科文组织把西湖文化景观写成一种人与自然共同完成的风景，我觉得这个说法非常准确。这里不是单纯的自然山水，也不是彻底人工的园林，而是一种经过长期整理后仍旧保有呼吸感的地方。</p>',
      '<p>清晨的西湖尤其好，因为声音少，水面显得更宽。你会看见有人跑步，有人拎着早餐，有人在桥边停一下就走。每个人都很轻，像从画里路过，没有人急着把这里占满。</p>',
      '<p>如果只允许我为杭州保留一个时刻，我可能不会选最热闹的黄昏，而会选这样的早晨。它没有把美景一口气推给你，而是让你在走路的时候，一点一点地被说服。</p>'
    ),
    '写西湖清晨的步行体验。真正动人的不是固定景点，而是湖、堤、桥、亭、远山在行走中不断重组。西湖之所以历久弥新，不只是因为景点知名，而是它把人工整理与自然呼吸维持在了极好的分寸上。',
    'PUBLIC',
    @lin_id,
    2,
    0,
    0,
    0,
    0,
    NOW() - INTERVAL 14 DAY
  ),
  (
    NOW() - INTERVAL 11 DAY,
    NOW() - INTERVAL 11 DAY,
    '在留园走一圈，才知道什么叫移步换景',
    '从园路、窗洞、廊下光线写苏州园林的节奏，也写为什么留园的安静不是空，而是层次。',
    'https://images.unsplash.com/photo-1502082553048-f009c37129b9?auto=format&fit=crop&w=1400&q=80',
    CONCAT(
      '<p>第一次去留园时，我本来只想看一看苏州园林最典型的样子，结果真正记住的不是哪一座厅堂，而是走路这件事本身。</p>',
      '<p>在留园里，人会下意识放慢。门洞、回廊、漏窗、假山和水面并不是并排陈列给你看的，它们会在转弯之后、抬头之后、停一下之后，重新出现一次。你明明没有走很远，却像被景色轻轻挪动了好几次。</p>',
      '<p>很多人说园林讲究移步换景，我以前总把它理解成一种视觉技巧。真正走进来之后才知道，它更像是一种节奏安排。哪里该收，哪里该放，哪里先让你看见一角树影，哪里再把整片庭院交出来，留园把这些分寸控制得非常稳。</p>',
      '<p>苏州园林管理部门这些年一直在做花艺、器物、盆景等不同形式的空间活动，我很喜欢这一点。因为园林最好的状态，本来就不该只是被围观的背景，而应该是可以承载生活美学的场所。茶、花、器、书，只要放得对，都能和园林互相成全。</p>',
      '<p>留园给我的感受不是空，而是层次。安静并不是因为声音少，而是因为每一处景都知道自己该停在什么位置，不抢，不挤，也不急着解释自己。</p>',
      '<p>走完一圈出来，街上的车声突然显得很近。我这才意识到，园林最厉害的地方，不是把人从现实里带走，而是把人的感官重新校准，再送回现实里。</p>'
    ),
    '在留园里，移步换景并不是抽象的美学术语，而是一种非常具体的步行节奏。门洞、回廊、窗景和庭院不会一次性摊开，而是在转折中层层出现，让人重新学会怎样看空间、看比例、看安静。',
    'PUBLIC',
    @chen_id,
    2,
    0,
    0,
    0,
    0,
    NOW() - INTERVAL 11 DAY
  ),
  (
    NOW() - INTERVAL 8 DAY,
    NOW() - INTERVAL 8 DAY,
    '武康路的梧桐落下时，街道像一部慢电影',
    '写衡复风貌区的一次散步观察：梧桐、老房子、店铺和行人的速度，怎样把街道变得温柔。',
    'https://images.unsplash.com/photo-1514565131-fce0801e5785?auto=format&fit=crop&w=1400&q=80',
    CONCAT(
      '<p>武康路适合下午四点以后去。太阳开始偏一点，树影被拉长，路边店铺还没到最拥挤的时候，整条街道像刚刚把音量调低。</p>',
      '<p>我喜欢这里，不只是因为老房子好看，而是因为它们真的让人愿意慢下来。梧桐树把天光切成一层一层的，楼的转角、阳台、窗框和立面细节都不需要你刻意找，走着走着就会被它们拦住。</p>',
      '<p>徐汇这一带的历史风貌保存得很好，武康路本身又像一条时间压缩带。不同年代、不同气质的建筑并排站着，却没有互相打架。你会看见英式小楼、装饰艺术风格的立面，也会看见今天的咖啡店、花店和书店，把新的生活塞进旧的壳里。</p>',
      '<p>近几年这条路上聚集了很多新品牌和小店，热闹是热闹的，但真正让我想回来很多次的，其实是步行体验。人行道尺度刚好，树荫刚好，临街界面也刚好，你可以随时停下来，却不会觉得自己挡住了谁。</p>',
      '<p>好街道不只是好看，还会替人保存情绪。武康路就是这样一种地方：即使什么都不买，什么都不打卡，只是沿着梧桐走一会儿，也会觉得一天里那些太硬的边角，被磨平了一点。</p>',
      '<p>所以我总觉得，武康路像一部慢电影。它没有情节上的大起大落，只是把光、影、建筑和人群放在一起，让你愿意继续往前走。</p>'
    ),
    '武康路的吸引力不止在老建筑本身，而在整条街的步行尺度和气氛。梧桐树、人行道、临街店铺与风貌建筑共同压低了城市速度，让人在上海中心城区也能获得一种近乎电影感的慢节奏。',
    'PUBLIC',
    @zhou_id,
    2,
    0,
    0,
    0,
    0,
    NOW() - INTERVAL 8 DAY
  ),
  (
    NOW() - INTERVAL 5 DAY,
    NOW() - INTERVAL 5 DAY,
    '看宋画里的雨后山色，才明白留白为什么有力量',
    '以故宫所藏《韩希孟绣宋元名迹册·米画山水图》为引子，写雨后山色、烟岚和东方视觉里的克制。',
    'https://images.unsplash.com/photo-1500534314209-a25ddb2bd429?auto=format&fit=crop&w=1400&q=80',
    CONCAT(
      '<p>最近在故宫博物院的数字藏品页面里看《韩希孟绣宋元名迹册·米画山水图》，停留了很久。它的尺寸并不宏大，画面也没有故意堆满内容，却让人很难移开视线。</p>',
      '<p>远山、云烟、层林和湿气被放在一张很克制的画面里，像一场刚停不久的雨，水汽还没有完全散掉。那种感觉并不是热闹地告诉你这里有山、有树、有风景，而是先把气息放进去，再让景物从气息里慢慢浮出来。</p>',
      '<p>我越来越觉得，东方视觉里真正耐看的部分，往往不是画了多少，而是留了多少。留白不是空白，而是一种让观看继续发生的余地。画面不把答案说满，眼睛和心就会自然往里走。</p>',
      '<p>韩希孟的这件作品带着一种非常细密的温柔。它让人想到江南山水里那种潮润、轻雾和不肯一次性铺开的景色。不是大开大合的壮阔，而是近乎耳语的层次。</p>',
      '<p>我们今天看展、看画，常常很容易被信息密度更高的作品吸走注意力。但真正能留下来的，反而经常是这种节制之物。它不争抢，只是在观看结束之后，仍旧把一种湿润的回声留在心里。</p>',
      '<p>如果说热闹是一种直接抵达，那么留白就是慢慢靠近。宋画和与之相关的绣品之所以动人，也许正因为它们总给观者保留了一点继续想象的空间。</p>'
    ),
    '从故宫所藏《韩希孟绣宋元名迹册·米画山水图》出发，讨论宋画气质中的留白、雨后山色和烟岚层次。真正有力量的画面往往不是信息堆叠，而是把观看的节奏放慢，让想象继续发生。',
    'PUBLIC',
    @song_id,
    4,
    0,
    0,
    0,
    0,
    NOW() - INTERVAL 5 DAY
  ),
  (
    NOW() - INTERVAL 2 DAY,
    NOW() - INTERVAL 2 DAY,
    '旧书店打烊前的二十分钟，最适合把一天收回来',
    '关于旧书店、黄灯和傍晚阅读的随笔，写一天结束前的安静如何被书页重新整理。',
    'https://images.unsplash.com/photo-1495446815901-a7297e633e8d?auto=format&fit=crop&w=1400&q=80',
    CONCAT(
      '<p>我很喜欢在旧书店快打烊的时候进去。</p>',
      '<p>那时店里的人已经不多了，白天翻书留下的响动也慢慢退下去，只剩下一点纸张摩擦的声音和柜台边很轻的说话声。黄灯把书背照得比白天更厚，也把人的脚步压得更慢。</p>',
      '<p>白天进书店，容易带着目标：要找哪一本，要不要下单，要不要比较版本。到了傍晚，尤其是临近打烊的时候，这种目标感会弱很多。你不是来解决什么问题，只是想让自己从一天的事务里退出一下，站到书架之间，重新把呼吸排整齐。</p>',
      '<p>我常常在这种时候随手翻散文、书信或者旧杂志。读到好的句子，并不会立刻兴奋，反而会先安静下来。像有人替你把脑子里那些杂乱的页面一张一张归档，让它们终于不再同时发亮。</p>',
      '<p>书店当然不是避难所，出去以后工作还在，消息也还在。但它能提供一种短暂而可靠的缓冲。你只需要给自己二十分钟，不追赶，不判断，不做决定，只是让眼睛沿着字慢慢走。</p>',
      '<p>等店员开始整理门口的小黑板，我通常也会把书轻轻合上。那一刻最像把一天收回来：不是结束，而是妥帖地放好。</p>'
    ),
    '写傍晚旧书店里的二十分钟。打烊前的书店没有白天的目标感，更适合让人从事务里退出来，靠阅读重新整理节奏。它不能替人解决问题，却能提供一段非常可靠的缓冲时间。',
    'PUBLIC',
    @admin_id,
    1,
    0,
    0,
    0,
    0,
    NOW() - INTERVAL 2 DAY
  );

SET @c1 = (SELECT id FROM contents WHERE title = '夜里把德彪西重新听了一遍，房间就慢了下来' LIMIT 1);
SET @c2 = (SELECT id FROM contents WHERE title = '西湖边的清晨，比照片里更安静' LIMIT 1);
SET @c3 = (SELECT id FROM contents WHERE title = '在留园走一圈，才知道什么叫移步换景' LIMIT 1);
SET @c4 = (SELECT id FROM contents WHERE title = '武康路的梧桐落下时，街道像一部慢电影' LIMIT 1);
SET @c5 = (SELECT id FROM contents WHERE title = '看宋画里的雨后山色，才明白留白为什么有力量' LIMIT 1);
SET @c6 = (SELECT id FROM contents WHERE title = '旧书店打烊前的二十分钟，最适合把一天收回来' LIMIT 1);

INSERT INTO tags (created_at, updated_at, name)
VALUES
  (NOW(), NOW(), '古典音乐'),
  (NOW(), NOW(), '夜听'),
  (NOW(), NOW(), '西湖'),
  (NOW(), NOW(), '清晨散步'),
  (NOW(), NOW(), '苏州园林'),
  (NOW(), NOW(), '城市观察'),
  (NOW(), NOW(), '武康路'),
  (NOW(), NOW(), '宋画'),
  (NOW(), NOW(), '展览手记'),
  (NOW(), NOW(), '书店'),
  (NOW(), NOW(), '阅读');

INSERT INTO content_tags (content_id, tag_id)
SELECT @c1, id FROM tags WHERE name IN ('古典音乐', '夜听');

INSERT INTO content_tags (content_id, tag_id)
SELECT @c2, id FROM tags WHERE name IN ('西湖', '清晨散步');

INSERT INTO content_tags (content_id, tag_id)
SELECT @c3, id FROM tags WHERE name IN ('苏州园林', '城市观察');

INSERT INTO content_tags (content_id, tag_id)
SELECT @c4, id FROM tags WHERE name IN ('武康路', '城市观察');

INSERT INTO content_tags (content_id, tag_id)
SELECT @c5, id FROM tags WHERE name IN ('宋画', '展览手记');

INSERT INTO content_tags (content_id, tag_id)
SELECT @c6, id FROM tags WHERE name IN ('书店', '阅读');

INSERT INTO media_files (
  created_at,
  updated_at,
  file_name,
  original_name,
  url,
  type,
  file_size,
  owner_id,
  content_id
)
VALUES
  (
    NOW() - INTERVAL 14 DAY,
    NOW() - INTERVAL 14 DAY,
    'westlake-morning-cover.jpg',
    'westlake-morning-cover.jpg',
    'https://images.unsplash.com/photo-1528127269322-539801943592?auto=format&fit=crop&w=1400&q=80',
    'IMAGE',
    0,
    @lin_id,
    @c2
  ),
  (
    NOW() - INTERVAL 8 DAY,
    NOW() - INTERVAL 8 DAY,
    'wukang-road-detail.jpg',
    'wukang-road-detail.jpg',
    'https://images.unsplash.com/photo-1480714378408-67cf0d13bc1b?auto=format&fit=crop&w=1400&q=80',
    'IMAGE',
    0,
    @zhou_id,
    @c4
  ),
  (
    NOW() - INTERVAL 5 DAY,
    NOW() - INTERVAL 5 DAY,
    'song-painting-detail.jpg',
    'song-painting-detail.jpg',
    'https://images.unsplash.com/photo-1518998053901-5348d3961a04?auto=format&fit=crop&w=1400&q=80',
    'IMAGE',
    0,
    @song_id,
    @c5
  );

INSERT INTO comments (
  created_at,
  updated_at,
  content_id,
  author_id,
  parent_id,
  body,
  status
)
VALUES
  (
    NOW() - INTERVAL 17 DAY,
    NOW() - INTERVAL 17 DAY,
    @c1,
    @song_id,
    NULL,
    '读到最后一句时，刚好窗外也有风。很久没有把一首曲子完整听完了。',
    'APPROVED'
  );

SET @cm1 = LAST_INSERT_ID();

INSERT INTO comments (
  created_at,
  updated_at,
  content_id,
  author_id,
  parent_id,
  body,
  status
)
VALUES
  (
    NOW() - INTERVAL 17 DAY + INTERVAL 20 MINUTE,
    NOW() - INTERVAL 17 DAY + INTERVAL 20 MINUTE,
    @c1,
    @admin_id,
    @cm1,
    '我最近也在练习把歌单听短一点，把一首作品听完整一点。',
    'APPROVED'
  );

INSERT INTO comments (
  created_at,
  updated_at,
  content_id,
  author_id,
  parent_id,
  body,
  status
)
VALUES
  (
    NOW() - INTERVAL 13 DAY,
    NOW() - INTERVAL 13 DAY,
    @c2,
    @zhou_id,
    NULL,
    '西湖真正动人的确实不是一个固定机位，而是走过去时风景一点点被打开。',
    'APPROVED'
  ),
  (
    NOW() - INTERVAL 10 DAY,
    NOW() - INTERVAL 10 DAY,
    @c3,
    @admin_id,
    NULL,
    '园林最难的是分寸，明明很满，却从不让人觉得挤。',
    'APPROVED'
  );

SET @cm2 = (SELECT id FROM comments WHERE content_id = @c3 AND parent_id IS NULL LIMIT 1);

INSERT INTO comments (
  created_at,
  updated_at,
  content_id,
  author_id,
  parent_id,
  body,
  status
)
VALUES
  (
    NOW() - INTERVAL 10 DAY + INTERVAL 15 MINUTE,
    NOW() - INTERVAL 10 DAY + INTERVAL 15 MINUTE,
    @c3,
    @chen_id,
    @cm2,
    '是的，留园最打动我的也是这种刚刚好的克制。',
    'APPROVED'
  ),
  (
    NOW() - INTERVAL 7 DAY,
    NOW() - INTERVAL 7 DAY,
    @c4,
    @lin_id,
    NULL,
    '武康路最适合工作日傍晚去，行人少一点，梧桐的影子会更长。',
    'APPROVED'
  ),
  (
    NOW() - INTERVAL 4 DAY,
    NOW() - INTERVAL 4 DAY,
    @c5,
    @admin_id,
    NULL,
    '你把画面里的湿气写出来了，这一点特别难得。',
    'APPROVED'
  ),
  (
    NOW() - INTERVAL 1 DAY,
    NOW() - INTERVAL 1 DAY,
    @c6,
    @song_id,
    NULL,
    '旧书店总让人愿意把手机收起来，这种缓冲现在太稀缺了。',
    'APPROVED'
  );

INSERT INTO likes (
  created_at,
  updated_at,
  user_id,
  content_id
)
VALUES
  (NOW() - INTERVAL 17 DAY, NOW() - INTERVAL 17 DAY, @lin_id, @c1),
  (NOW() - INTERVAL 17 DAY, NOW() - INTERVAL 17 DAY, @chen_id, @c1),
  (NOW() - INTERVAL 16 DAY, NOW() - INTERVAL 16 DAY, @song_id, @c1),
  (NOW() - INTERVAL 13 DAY, NOW() - INTERVAL 13 DAY, @admin_id, @c2),
  (NOW() - INTERVAL 13 DAY, NOW() - INTERVAL 13 DAY, @zhou_id, @c2),
  (NOW() - INTERVAL 9 DAY, NOW() - INTERVAL 9 DAY, @lin_id, @c3),
  (NOW() - INTERVAL 9 DAY, NOW() - INTERVAL 9 DAY, @song_id, @c3),
  (NOW() - INTERVAL 6 DAY, NOW() - INTERVAL 6 DAY, @admin_id, @c4),
  (NOW() - INTERVAL 6 DAY, NOW() - INTERVAL 6 DAY, @chen_id, @c4),
  (NOW() - INTERVAL 3 DAY, NOW() - INTERVAL 3 DAY, @admin_id, @c5),
  (NOW() - INTERVAL 3 DAY, NOW() - INTERVAL 3 DAY, @lin_id, @c5),
  (NOW() - INTERVAL 1 DAY, NOW() - INTERVAL 1 DAY, @chen_id, @c6),
  (NOW() - INTERVAL 1 DAY, NOW() - INTERVAL 1 DAY, @song_id, @c6);

INSERT INTO favorites (
  created_at,
  updated_at,
  user_id,
  content_id
)
VALUES
  (NOW() - INTERVAL 16 DAY, NOW() - INTERVAL 16 DAY, @song_id, @c1),
  (NOW() - INTERVAL 12 DAY, NOW() - INTERVAL 12 DAY, @chen_id, @c2),
  (NOW() - INTERVAL 8 DAY, NOW() - INTERVAL 8 DAY, @admin_id, @c3),
  (NOW() - INTERVAL 5 DAY, NOW() - INTERVAL 5 DAY, @zhou_id, @c5),
  (NOW() - INTERVAL 1 DAY, NOW() - INTERVAL 1 DAY, @lin_id, @c6);

UPDATE contents
SET view_count = CASE id
  WHEN @c1 THEN 286
  WHEN @c2 THEN 241
  WHEN @c3 THEN 198
  WHEN @c4 THEN 224
  WHEN @c5 THEN 176
  WHEN @c6 THEN 153
  ELSE 0
END;

UPDATE contents c
SET
  comment_count = (
    SELECT COUNT(*)
    FROM comments cm
    WHERE cm.content_id = c.id
      AND cm.status = 'APPROVED'
  ),
  like_count = (
    SELECT COUNT(*)
    FROM likes l
    WHERE l.content_id = c.id
  ),
  favorite_count = (
    SELECT COUNT(*)
    FROM favorites f
    WHERE f.content_id = c.id
  );

COMMIT;
