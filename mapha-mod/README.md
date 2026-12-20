# ElementMagic v3 (Fabric 1.21.1)

Mod id nội bộ vẫn là `mapha` (giữ nguyên lệnh `/mapha`, vật phẩm `mapha:...`).

## Có gì trong v3
- 6 nguyên tố người chơi: Lửa, Băng, Nước, Cây, Đất, Lôi (5–6 chiêu mỗi hệ).
- 3 hệ mới của quái/boss: **Độc, Tình Yêu, Bóng Tối** (5 chiêu mỗi hệ). Người chơi không random ra; admin thử bằng `/mapha set doc|tinh|toi`.
- Quái: Goblin, Slime, Sói Lôi, Orc, **Rắn Độc (Lv30), Succubus (Lv45, pháo đài Nether), Người Bí Ẩn (Lv70, chủ yếu The End)**.
- Boss: Sói Vương Lôi (đã giảm sức mạnh), **Succubus King (Lv50, hiện khi giết 10 Succubus), Trăn Lửa (rừng bị cháy lớn), Khối END Một Mắt (The End)**.
- Giáp dân làng (rơi 15%/món khi giết dân làng): +4 máu/món, tăng nông sản; dân làng đòi giá cao hơn.
- Kiếm: Slime (Phổ Thông, rơi từ Slime 15%), Nanh Sói (Hiếm), Nọc Rắn (Sử Thi), Lôi Đình (Huyền Thoại), Vương Kiếm (Vô Địch).
- Thanh máu có số, hồi sinh đầy máu/mana, hiệu ứng đổi hệ, vùng ma pháp to theo cấp.

## Build
JDK 21 + Gradle 8.12: `gradle wrapper` rồi `./gradlew build`. Jar ở `build/libs/ElementMagic-3.0.0.jar`.
Hoặc đẩy lên GitHub, tab Actions sẽ tự build (`.github/workflows/build.yml`).

## Điều khiển
Z X C V B N = chiêu 1..6 | G đổi hệ | K bảng phép | Shift khi dùng chiêu = Overcharge | Chuột trái bắn cầu sét (Lôi chiêu 3)

## Lệnh (OP)
/mapha set <lua|bang|nuoc|cay|dat|loi|doc|tinh|toi> | all | reroll | mana | boss
Lấy đồ: `/give @s mapha:<tên>` hoặc tab sáng tạo "ElementMagic v3".
