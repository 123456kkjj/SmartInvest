
-- 文件夹
UPDATE write_material t, write_material p
SET t.path = CONCAT(p.path, '/', t.file_name)
WHERE t.parent_id = p.id AND t.material_type = 1 and t.parent_id != -1;

-- 文件
UPDATE write_material t, write_material p
SET t.path = CONCAT(p.path, '/', t.file_name)
WHERE t.parent_id = p.id AND t.material_type = 2;