-- Stations
INSERT IGNORE INTO stations (code, name, city, state, latitude, longitude) VALUES
('NDLS', 'New Delhi',          'New Delhi',  'Delhi',         28.6139,  77.2090),
('BCT',  'Mumbai Central',     'Mumbai',     'Maharashtra',   18.9711,  72.8197),
('HWH',  'Howrah Junction',    'Kolkata',    'West Bengal',   22.5839,  88.3424),
('MAS',  'Chennai Central',    'Chennai',    'Tamil Nadu',    13.0827,  80.2707),
('SBC',  'KSR Bengaluru',      'Bengaluru',  'Karnataka',     12.9784,  77.5739),
('SC',   'Secunderabad',       'Hyderabad',  'Telangana',     17.4344,  78.5013),
('JP',   'Jaipur Junction',    'Jaipur',     'Rajasthan',     26.9124,  75.7873),
('NGP',  'Nagpur Junction',    'Nagpur',     'Maharashtra',   21.1458,  79.0882),
('PNBE', 'Patna Junction',     'Patna',      'Bihar',         25.6049,  85.1376),
('CNB',  'Kanpur Central',     'Kanpur',     'Uttar Pradesh', 26.4490,  80.3319),
('ALD',  'Prayagraj Junction', 'Prayagraj',  'Uttar Pradesh', 25.4358,  81.8463),
('AGC',  'Agra Cantonment',    'Agra',       'Uttar Pradesh', 27.1592,  78.0483),
('BPL',  'Bhopal Junction',    'Bhopal',     'Madhya Pradesh',23.2599,  77.4126),
('ST',   'Surat',              'Surat',      'Gujarat',       21.1702,  72.8311),
('BRC',  'Vadodara Junction',  'Vadodara',   'Gujarat',       22.3144,  73.1932),
('KOTA', 'Kota Junction',      'Kota',       'Rajasthan',     25.1803,  75.8322),
('GWL',  'Gwalior Junction',   'Gwalior',    'Madhya Pradesh',26.2124,  78.1772),
('JHS',  'Jhansi Junction',    'Jhansi',     'Uttar Pradesh', 25.4484,  78.5685),
('NZM',  'Hazrat Nizamuddin',  'New Delhi',  'Delhi',         28.5894,  77.2519),
('LKO',  'Lucknow Charbagh',   'Lucknow',    'Uttar Pradesh', 26.8467,  80.9462),
('ADI',  'Ahmedabad Junction', 'Ahmedabad',  'Gujarat',       23.0258,  72.5967);

-- Trains (real Indian trains)
INSERT IGNORE INTO trains (train_number, train_name, total_rows, total_cols) VALUES
('12301', 'Howrah Rajdhani',        18, 6),
('12302', 'New Delhi Rajdhani',     18, 6),
('12951', 'Mumbai Rajdhani',        20, 6),
('12952', 'New Delhi Rajdhani',     20, 6),
('12259', 'Duronto Express',        16, 6),
('12260', 'Duronto Express',        16, 6),
('12001', 'New Delhi Shatabdi',     10, 6),
('12002', 'Bhopal Shatabdi',        10, 6),
('22691', 'Rajdhani Express',       18, 6),
('22692', 'Rajdhani Express',       18, 6),
('12621', 'Tamil Nadu Express',     20, 6),
('12622', 'Tamil Nadu Express',     20, 6),
('12627', 'Karnataka Express',      20, 6),
('12628', 'Karnataka Express',      20, 6),
('12649', 'Sampark Kranti',         16, 6),
('12650', 'Sampark Kranti',         16, 6),
('12429', 'Lucknow Mail',           14, 6),
('12430', 'Lucknow Mail',           14, 6),
('12723', 'Telangana Express',      18, 6),
('12724', 'Telangana Express',      18, 6);

-- Train-Station mappings with departure times
-- Howrah Rajdhani: HWH → NDLS
INSERT IGNORE INTO train_stations (train_id, station_id, arrival_time, departure_time, stop_number)
SELECT t.id, s.id,
       CASE s.code
           WHEN 'HWH'  THEN '17:05' WHEN 'PNBE' THEN '22:45'
           WHEN 'ALD'  THEN '03:15' WHEN 'CNB'  THEN '05:30'
           WHEN 'NDLS' THEN '09:55' END,
       CASE s.code
           WHEN 'HWH'  THEN '17:05' WHEN 'PNBE' THEN '22:50'
           WHEN 'ALD'  THEN '03:20' WHEN 'CNB'  THEN '05:35'
           WHEN 'NDLS' THEN '09:55' END,
       CASE s.code
           WHEN 'HWH'  THEN 1 WHEN 'PNBE' THEN 2
           WHEN 'ALD'  THEN 3 WHEN 'CNB'  THEN 4
           WHEN 'NDLS' THEN 5 END
FROM trains t, stations s
WHERE t.train_number = '12301'
  AND s.code IN ('HWH','PNBE','ALD','CNB','NDLS');

-- Mumbai Rajdhani: BCT → NDLS
INSERT IGNORE INTO train_stations (train_id, station_id, arrival_time, departure_time, stop_number)
SELECT t.id, s.id,
       CASE s.code
           WHEN 'BCT'  THEN '17:40' WHEN 'ST'   THEN '20:05'
           WHEN 'BRC'  THEN '21:10' WHEN 'ADI'  THEN '23:05'
           WHEN 'BPL'  THEN '05:15' WHEN 'AGC'  THEN '10:05'
           WHEN 'NDLS' THEN '08:35' END,
       CASE s.code
           WHEN 'BCT'  THEN '17:40' WHEN 'ST'   THEN '20:10'
           WHEN 'BRC'  THEN '21:15' WHEN 'ADI'  THEN '23:10'
           WHEN 'BPL'  THEN '05:20' WHEN 'AGC'  THEN '10:10'
           WHEN 'NDLS' THEN '08:35' END,
       CASE s.code
           WHEN 'BCT'  THEN 1 WHEN 'ST'  THEN 2 WHEN 'BRC' THEN 3
           WHEN 'ADI'  THEN 4 WHEN 'BPL' THEN 5 WHEN 'AGC' THEN 6
           WHEN 'NDLS' THEN 7 END
FROM trains t, stations s
WHERE t.train_number = '12951'
  AND s.code IN ('BCT','ST','BRC','ADI','BPL','AGC','NDLS');

-- Tamil Nadu Express: MAS → NDLS
INSERT IGNORE INTO train_stations (train_id, station_id, arrival_time, departure_time, stop_number)
SELECT t.id, s.id,
       CASE s.code
           WHEN 'MAS'  THEN '22:00' WHEN 'SC'   THEN '06:15'
           WHEN 'NGP'  THEN '14:15' WHEN 'BPL'  THEN '21:55'
           WHEN 'AGC'  THEN '05:40' WHEN 'NDLS' THEN '07:30' END,
       CASE s.code
           WHEN 'MAS'  THEN '22:00' WHEN 'SC'   THEN '06:20'
           WHEN 'NGP'  THEN '14:25' WHEN 'BPL'  THEN '22:05'
           WHEN 'AGC'  THEN '05:45' WHEN 'NDLS' THEN '07:30' END,
       CASE s.code
           WHEN 'MAS'  THEN 1 WHEN 'SC'  THEN 2 WHEN 'NGP' THEN 3
           WHEN 'BPL'  THEN 4 WHEN 'AGC' THEN 5 WHEN 'NDLS' THEN 6 END
FROM trains t, stations s
WHERE t.train_number = '12621'
  AND s.code IN ('MAS','SC','NGP','BPL','AGC','NDLS');

-- Karnataka Express: SBC → NDLS
INSERT IGNORE INTO train_stations (train_id, station_id, arrival_time, departure_time, stop_number)
SELECT t.id, s.id,
       CASE s.code
           WHEN 'SBC'  THEN '20:15' WHEN 'SC'   THEN '00:45'
           WHEN 'NGP'  THEN '09:45' WHEN 'BPL'  THEN '17:10'
           WHEN 'JHS'  THEN '20:35' WHEN 'AGC'  THEN '00:25'
           WHEN 'NDLS' THEN '06:30' END,
       CASE s.code
           WHEN 'SBC'  THEN '20:15' WHEN 'SC'   THEN '00:50'
           WHEN 'NGP'  THEN '09:55' WHEN 'BPL'  THEN '17:20'
           WHEN 'JHS'  THEN '20:45' WHEN 'AGC'  THEN '00:30'
           WHEN 'NDLS' THEN '06:30' END,
       CASE s.code
           WHEN 'SBC'  THEN 1 WHEN 'SC'  THEN 2 WHEN 'NGP' THEN 3
           WHEN 'BPL'  THEN 4 WHEN 'JHS' THEN 5 WHEN 'AGC' THEN 6
           WHEN 'NDLS' THEN 7 END
FROM trains t, stations s
WHERE t.train_number = '12627'
  AND s.code IN ('SBC','SC','NGP','BPL','JHS','AGC','NDLS');

-- Shatabdi: NDLS → BPL
INSERT IGNORE INTO train_stations (train_id, station_id, arrival_time, departure_time, stop_number)
SELECT t.id, s.id,
       CASE s.code
           WHEN 'NDLS' THEN '06:00' WHEN 'AGC'  THEN '08:10'
           WHEN 'GWL'  THEN '09:30' WHEN 'JHS'  THEN '10:55'
           WHEN 'BPL'  THEN '14:00' END,
       CASE s.code
           WHEN 'NDLS' THEN '06:00' WHEN 'AGC'  THEN '08:12'
           WHEN 'GWL'  THEN '09:32' WHEN 'JHS'  THEN '10:57'
           WHEN 'BPL'  THEN '14:00' END,
       CASE s.code
           WHEN 'NDLS' THEN 1 WHEN 'AGC' THEN 2 WHEN 'GWL' THEN 3
           WHEN 'JHS'  THEN 4 WHEN 'BPL' THEN 5 END
FROM trains t, stations s
WHERE t.train_number = '12001'
  AND s.code IN ('NDLS','AGC','GWL','JHS','BPL');

-- Lucknow Mail: NDLS → LKO
INSERT IGNORE INTO train_stations (train_id, station_id, arrival_time, departure_time, stop_number)
SELECT t.id, s.id,
       CASE s.code
           WHEN 'NDLS' THEN '22:15' WHEN 'CNB'  THEN '04:30'
           WHEN 'LKO'  THEN '07:00' END,
       CASE s.code
           WHEN 'NDLS' THEN '22:15' WHEN 'CNB'  THEN '04:35'
           WHEN 'LKO'  THEN '07:00' END,
       CASE s.code
           WHEN 'NDLS' THEN 1 WHEN 'CNB' THEN 2 WHEN 'LKO' THEN 3 END
FROM trains t, stations s
WHERE t.train_number = '12429'
  AND s.code IN ('NDLS','CNB','LKO');

-- Telangana Express: SC → NDLS
INSERT IGNORE INTO train_stations (train_id, station_id, arrival_time, departure_time, stop_number)
SELECT t.id, s.id,
       CASE s.code
           WHEN 'SC'   THEN '06:20' WHEN 'NGP'  THEN '15:50'
           WHEN 'BPL'  THEN '23:15' WHEN 'AGC'  THEN '07:00'
           WHEN 'NDLS' THEN '10:00' END,
       CASE s.code
           WHEN 'SC'   THEN '06:20' WHEN 'NGP'  THEN '16:00'
           WHEN 'BPL'  THEN '23:25' WHEN 'AGC'  THEN '07:05'
           WHEN 'NDLS' THEN '10:00' END,
       CASE s.code
           WHEN 'SC'  THEN 1 WHEN 'NGP' THEN 2 WHEN 'BPL' THEN 3
           WHEN 'AGC' THEN 4 WHEN 'NDLS' THEN 5 END
FROM trains t, stations s
WHERE t.train_number = '12723'
  AND s.code IN ('SC','NGP','BPL','AGC','NDLS');