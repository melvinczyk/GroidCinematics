vec3 blood(int move){
 if(move==2)return vec3(.70,.025,.12);if(move==6)return vec3(1.,.10,.025);
 if(move==9)return vec3(1.,.006,.022);if(move==4)return vec3(.90,.003,.045);
 return vec3(1.,.012,.035);
}
vec3 edgeColor(int move){if(move==2)return vec3(1.,.18,.29);if(move==9||move==4)return vec3(1.,.045,.10);return vec3(1.,.29,.16);}
