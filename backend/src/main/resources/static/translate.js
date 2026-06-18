const fs = require('fs');
const path = require('path');

const filePath = path.join('C:', 'Downloads', 'medic-bootstrap-main', 'font-end', 'index.html');
let content = fs.readFileSync(filePath, 'utf8');

// Section CTA
content = content.replace(/Lorem ipsum dolor sit, amet consectetur adipisicing elit\./g, 'Hỗ trợ y tế khẩn cấp, có mặt chuẩn bị nhanh chóng để đảm bảo an toàn cho mọi bệnh nhân.');
content = content.replace(/Lorem ipsum dolor, sit amet consectetur adipisicing elit\. Inventore dignissimos officia dicta suscipit\s*vel eum/g, 'Đội ngũ y bác sĩ luôn sẵn sàng túc trực 24/7 để chăm sóc sức khỏe cho bạn và gia đình mọi lúc mọi nơi.');

// Section Best Features
content = content.replace(/Lorem ipsum dolor sit amet consectetur adipisicing elit\. Ipsam magni in at debitis <br> nam error officia vero tempora alias\? Sunt\?/g, 'Hệ thống trang thiết bị hiện đại kết hợp với đội ngũ y bác sĩ tận tâm, <br> mang lại chất lượng khám chữa bệnh hàng đầu.');
content = content.replace(/Lorem ipsum dolor sit amet consectetur adipisicing elit\. Nihil ducimus veniam illo quibusdam pariatur\s*ex sunt, est aspernatur\s*at debitis eius vitae vel nostrum dolorem labore autem corrupti odit mollitia\?/g, 'Cung cấp phác đồ điều trị chuyên sâu, ứng dụng công nghệ y khoa tiên tiến giúp tối ưu quá trình điều trị.');

// Tab Services
content = content.replace(/The implant fixture is first placed, so that it ilikely to osseointegrate,\s*then a dental prosthetic is added\.\s*then a dental prosthetic is added\.then a dental pros- thetic is added\./g, 'Phòng khám và dịch vụ không ngừng cải thiện, đảm bảo vệ sinh. Quá trình thăm khám an toàn và hỗ trợ người bệnh xuyên suốt 24/7.');
content = content.replace(/Whitening is among the most popular dental/g, 'Trang thiết bị y khoa tiêu chuẩn đạt chuẩn an toàn.');
content = content.replace(/Teeth cleaning is part of oral hygiene and\s*involves/g, 'Đội ngũ hỗ trợ thân thiện, dịch vụ tư vấn nhiệt tình.');

// Provided Services
content = content.replace(/Provided\s*<span>Services<\/span>/g, 'Dịch Vụ\n        <span> Cung Cấp<\/span>');
content = content.replace(/Lorem ipsum, dolor sit amet consectetur adipisicing elit\. Lorem ipsum dolor sit amet\. qui suscipit atque <br>\s*fugiat officia corporis rerum eaque neque totam animi, sapiente culpa\. Architecto!/g, 'Mang đến các dịch vụ y tế toàn diện từ cơ bản và chuyên sâu,<br> cam kết sức khỏe cộng đồng.');
content = content.replace(/Lorem ipsum dolor sit amet consectetur adipisicing elit\. Suscipit, vero\./g, 'Cung cấp trải nghiệm khám chữa bệnh tiện lợi, nhanh gọn và cực kỳ an toàn.');

// Team
content = content.replace(/Lorem ipsum dolor sit amet consectetur adipisicing elit\. Voluptatem illo, rerum\s*<br>natus nobis deleniti doloremque minima odit voluptatibus ipsam animi\?/g, 'Các chuyên gia y tế với nhiều năm kinh nghiệm, luôn tận tụy\n        <br>và đặt sức khỏe bệnh nhân lên ưu tiên cao nhất.');
content = content.replace(/Lorem ipsum dolor sit, amet consectetur adipisicing elit\. Dignissimos, aspernatur\./g, 'Chuyên gia uy tín hàng đầu, đảm nhiệm nhiều ca phức tạp.');
content = content.replace(/Dr\. Robert Barrethion/g, 'BS. Lý Quốc Việt');
content = content.replace(/Dr\. Marry Lou/g, 'BS. Trần Ngọc Nhi');
content = content.replace(/Dr\. Sansa Stark/g, 'BS. Nguyễn Tấn Dũng');

// Testimonials
content = content.replace(/Neque porro quisquam est, qui dolorem ipsum quia consectetur, dolor sit amet, consectetur, numquam Lorem\s*ipsum dolor sit amet consectetur adipisicing elit\. Molestias, at\?/g, 'Tôi rất an tâm khi khám bệnh tại đây. Bác sĩ tư vấn rất kỹ lưỡng, đặc biệt là cơ sở vật chất cực kỳ khang trang sạch sẽ.');
content = content.replace(/Adam Rose/g, 'Trần Minh Hải');
content = content.replace(/David Warner/g, 'Nguyễn An Phú');
content = content.replace(/Amy Adams/g, 'Lê Diệp Thảo');

// FAQ
content = content.replace(/Why Should I choose Medical Health/g, 'Tại sao bạn nên chọn Của Chúng Tôi?');
content = content.replace(/What are the Centre’s visiting hours\?/g, 'Giờ khám bệnh của trung tâm là khi nào?');
content = content.replace(/How many visitors are allowed\?/g, 'Quy định về số lượng người và giờ giấc ra sao?');
content = content.replace(/Anim pariatur cliche reprehenderit,\s*enim eiusmod high life accusamus terry richardson ad squid\. 3 wolf moon\s*officia aute,\s*non cupidatat skateboard dolor brunch\. Food truck quinoa nesciunt laborum eiusmod\. Brunch 3 wolf moon\s*tempor,\s*sunt aliqua put a bird on it squid single-origin coffee nulla assumenda shoreditch et\. Nihil anim keffiyeh\s*helvetica, craft beer labore wes anderson cred nesciunt sapiente ea proident\. Ad vegan excepteur butcher\s*vice lomo\. Leggings occaecat craft beer farm-to-table, raw denim aesthetic synth nesciunt you probably\s*haven't\s*heard of them accusamus labore sustainable VHS\./g, 'Mọi quy trình tại đây đều được giám sát khắt khe nhằm mang đến cho bạn trải nghiệm khám và điều trị ưng ý nhất. Chúng tôi mong muốn mỗi bệnh nhân xuất viện đều mang trong mình sức khỏe và niềm vui trọn vẹn.');

// Others
content = content.replace(/>Dormamu Clinic</g, '>Đa Khoa<');
content = content.replace(/>Orthopadic Liabilities</g, '>Chỉnh Hình<');
content = content.replace(/>Dental Clinic</g, '>Nha Khoa<');
content = content.replace(/>Psycological Clinic</g, '>Tâm Lý Học<');
content = content.replace(/>Gynaecological Clinic</g, '>Phụ Khoa<');

// Tab titles
content = content.replace(/>dormitory</g, '>lưu trú<');
content = content.replace(/>orthopedic</g, '>chỉnh hình<');
content = content.replace(/>sonogram</g, '>siêu âm<');
content = content.replace(/>x-ray</g, '>x-quang<');
content = content.replace(/>diagnostic</g, '>chẩn đoán<');

// Fix headers in tabs
content = content.replace(/<h3>dormitory<\/h3>/g, '<h3>lưu trú</h3>');
content = content.replace(/<h3>orthopedic<\/h3>/g, '<h3>chỉnh hình</h3>');
content = content.replace(/<h3>sonogram<\/h3>/g, '<h3>siêu âm</h3>');
content = content.replace(/<h3>x-ray<\/h3>/g, '<h3>x-quang</h3>');
content = content.replace(/<h3>diagnostic<\/h3>/g, '<h3>chẩn đoán</h3>');

fs.writeFileSync(filePath, content, 'utf8');
console.log('Translations applied successfully!');
