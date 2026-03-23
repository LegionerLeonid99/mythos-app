package com.example.myapplication

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.layout.*
import androidx.compose.ui.text.font.*
import androidx.compose.ui.unit.*
import coil3.compose.AsyncImage
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight

@Composable
fun Dashboard() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(color = Color(0xFFFFFFFF))
    ) {
        // Scrollable content
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight()
                .verticalScroll(rememberScrollState())
        ) {
            // Header
            Column(
                modifier = Modifier
                    .padding(bottom = 24.dp)
                    .fillMaxWidth()
                    .background(color = Color(0xFFFFFFFF))
            ) {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .padding(bottom = 12.dp)
                        .fillMaxWidth()
                ) {}
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .padding(bottom = 24.dp, start = 16.dp, end = 16.dp)
                        .fillMaxWidth()
                ) {}
                HorizontalDivider(color = Color(0xFFE5E5EA), thickness = 1.dp)
            }

            // Status bar
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .padding(bottom = 24.dp, start = 20.dp, end = 20.dp)
                    .clip(shape = RoundedCornerShape(12.dp))
                    .fillMaxWidth()
                    .background(color = Color(0xFFF0FFFC), shape = RoundedCornerShape(12.dp))
                    .padding(16.dp)
            ) {
                AsyncImage(
                    model = "https://storage.googleapis.com/tagjs-prod.appspot.com/v1/s6Iu1tVgeK/lx8y13v3_expires_30_days.png",
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .padding(end = 12.dp)
                        .clip(shape = RoundedCornerShape(12.dp))
                        .width(40.dp).height(40.dp)
                )
                Column {
                    Text(
                        "Currently Online",
                        color = Color(0xFF181920),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(end = 65.dp)
                    )
                    Text(
                        "Ready for new job assignments",
                        color = Color(0xFF343642),
                        fontSize = 12.sp
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                AsyncImage(
                    model = "https://storage.googleapis.com/tagjs-prod.appspot.com/v1/s6Iu1tVgeK/ft9rle5x_expires_30_days.png",
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .clip(shape = RoundedCornerShape(12.dp))
                        .width(44.dp).height(24.dp)
                )
            }

            // New Opportunities header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .padding(bottom = 16.dp, start = 20.dp, end = 20.dp)
                    .fillMaxWidth()
            ) {
                Text(
                    "New Opportunities",
                    color = Color(0xFF181920),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(end = 9.dp).weight(1f)
                )
                Box(
                    modifier = Modifier
                        .padding(end = 9.dp)
                        .clip(shape = RoundedCornerShape(4.dp))
                        .width(8.dp).height(8.dp)
                        .background(color = Color(0xFFE83030), shape = RoundedCornerShape(4.dp))
                )
                Spacer(modifier = Modifier.height(28.dp).weight(1f))
            }

            // Job offer card
            Column(
                modifier = Modifier
                    .padding(bottom = 26.dp, start = 20.dp, end = 20.dp)
                    .clip(shape = RoundedCornerShape(12.dp))
                    .fillMaxWidth()
                    .background(color = Color(0xFFFFFFFF), shape = RoundedCornerShape(12.dp))
                    .padding(bottom = 16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .padding(bottom = 16.dp)
                        .fillMaxWidth()
                        .background(color = Color(0xFF00E6BF))
                        .padding(vertical = 6.dp, horizontal = 16.dp)
                ) {
                    AsyncImage(
                        model = "https://storage.googleapis.com/tagjs-prod.appspot.com/v1/s6Iu1tVgeK/bpxdouat_expires_30_days.png",
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.padding(end = 4.dp).width(12.dp).height(12.dp)
                    )
                    Text("New Job Offer", color = Color(0xFFFFFFFF), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.weight(1f))
                    Text("Expires in 01:45", color = Color(0xFFFFFFFF), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .padding(bottom = 4.dp, start = 24.dp, end = 24.dp)
                        .fillMaxWidth()
                ) {
                    Text(
                        "Emergency Boiler Repair",
                        color = Color(0xFF181920),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.width(162.dp)
                    )
                    Column(
                        modifier = Modifier
                            .border(width = 1.dp, color = Color(0xFF00E6BF), shape = RoundedCornerShape(11.dp))
                            .clip(shape = RoundedCornerShape(11.dp))
                            .background(color = Color(0x0D00E6BF), shape = RoundedCornerShape(11.dp))
                            .clickable { }
                            .padding(vertical = 1.dp, horizontal = 11.dp)
                    ) {
                        Text("High Priority", color = Color(0xFF00E6BF), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(bottom = 8.dp, start = 24.dp)
                ) {
                    AsyncImage(
                        model = "https://storage.googleapis.com/tagjs-prod.appspot.com/v1/s6Iu1tVgeK/fdk9gbhq_expires_30_days.png",
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .padding(end = 4.dp)
                            .clip(shape = RoundedCornerShape(12.dp))
                            .width(13.dp).height(13.dp)
                    )
                    Text("2.4 miles away • Kensington, SW7", color = Color(0xFF343642), fontSize = 14.sp, modifier = Modifier.width(175.dp))
                }
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .padding(bottom = 16.dp, start = 24.dp, end = 24.dp)
                        .clip(shape = RoundedCornerShape(14.dp))
                        .fillMaxWidth()
                        .background(color = Color(0x4DF3F4F6), shape = RoundedCornerShape(14.dp))
                        .padding(vertical = 12.dp, horizontal = 26.dp)
                ) {
                    Column {
                        Text("Est. Pay", color = Color(0xFF343642), fontSize = 10.sp)
                        Text("£120.00", color = Color(0xFF181920), fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                    Column {
                        Text("Duration", color = Color(0xFF343642), fontSize = 10.sp)
                        Text("~45m", color = Color(0xFF181920), fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                    Column {
                        Text("Distance", color = Color(0xFF343642), fontSize = 10.sp)
                        Text("12 min", color = Color(0xFF181920), fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 16.dp).fillMaxWidth()
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .padding(end = 12.dp)
                            .border(width = 1.dp, color = Color(0xFFE0E1E6), shape = RoundedCornerShape(10.dp))
                            .clip(shape = RoundedCornerShape(10.dp))
                            .weight(1f)
                            .background(color = Color(0xFFFFFFFF), shape = RoundedCornerShape(10.dp))
                            .clickable { }
                            .padding(vertical = 13.dp)
                    ) {
                        Text("Decline", color = Color(0xFF181920), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(shape = RoundedCornerShape(10.dp))
                            .weight(1f)
                            .background(color = Color(0xFF00E6BF), shape = RoundedCornerShape(10.dp))
                            .clickable { }
                            .padding(vertical = 13.dp)
                    ) {
                        Text("View Details", color = Color(0xFFFFFFFF), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Upcoming Tasks header
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .padding(bottom = 26.dp, start = 20.dp, end = 20.dp)
                    .fillMaxWidth()
            ) {
                Text("Upcoming Tasks", color = Color(0xFF181920), fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text("See All", color = Color(0xFF00E6BF), fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }

            // Task 1 - Annual Gas Safety Check
            Column(
                modifier = Modifier
                    .padding(bottom = 16.dp, start = 20.dp, end = 20.dp)
                    .fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .padding(bottom = 17.dp, start = 4.dp, end = 4.dp)
                        .fillMaxWidth()
                ) {
                    AsyncImage(
                        model = "https://storage.googleapis.com/tagjs-prod.appspot.com/v1/s6Iu1tVgeK/uzexg1zl_expires_30_days.png",
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.padding(end = 16.dp).width(48.dp).height(48.dp)
                    )
                    Column {
                        Text(
                            "Annual Gas Safety Check",
                            color = Color(0xFF181920),
                            fontSize = 14.sp,
                            modifier = Modifier.padding(bottom = 3.dp)
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            AsyncImage(
                                model = "https://storage.googleapis.com/tagjs-prod.appspot.com/v1/s6Iu1tVgeK/nc0rgfb9_expires_30_days.png",
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.padding(end = 4.dp).width(12.dp).height(12.dp)
                            )
                            Text("Today, 14:30", color = Color(0xFF343642), fontSize = 12.sp, modifier = Modifier.padding(end = 13.dp))
                            AsyncImage(
                                model = "https://storage.googleapis.com/tagjs-prod.appspot.com/v1/s6Iu1tVgeK/5ms9uxtf_expires_30_days.png",
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.padding(end = 4.dp).width(12.dp).height(12.dp)
                            )
                            Text("Greenwich, SE10", color = Color(0xFF343642), fontSize = 12.sp)
                        }
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = Color(0xFF343642),
                        modifier = Modifier.size(20.dp)
                    )
                }
                HorizontalDivider(color = Color(0xFFE5E5EA), thickness = 1.dp)
            }

            // Task 2 - Circuit Breaker Replacement
            Column(
                modifier = Modifier
                    .padding(bottom = 16.dp, start = 20.dp, end = 20.dp)
                    .fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .padding(bottom = 17.dp, start = 4.dp, end = 4.dp)
                        .fillMaxWidth()
                ) {
                    AsyncImage(
                        model = "https://storage.googleapis.com/tagjs-prod.appspot.com/v1/s6Iu1tVgeK/r249pwlt_expires_30_days.png",
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.padding(end = 16.dp).width(48.dp).height(48.dp)
                    )
                    Column {
                        Text(
                            "Circuit Breaker Replacement",
                            color = Color(0xFF181920),
                            fontSize = 14.sp,
                            modifier = Modifier.padding(bottom = 3.dp)
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            AsyncImage(
                                model = "https://storage.googleapis.com/tagjs-prod.appspot.com/v1/s6Iu1tVgeK/vkfs1xmu_expires_30_days.png",
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.padding(end = 4.dp).width(12.dp).height(12.dp)
                            )
                            Text("Tomorrow, 09:00", color = Color(0xFF343642), fontSize = 12.sp, modifier = Modifier.padding(end = 13.dp))
                            AsyncImage(
                                model = "https://storage.googleapis.com/tagjs-prod.appspot.com/v1/s6Iu1tVgeK/sj8mjj3x_expires_30_days.png",
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.padding(end = 3.dp).width(12.dp).height(12.dp)
                            )
                            Text("Chelsea, SW3", color = Color(0xFF343642), fontSize = 12.sp)
                        }
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = Color(0xFF343642),
                        modifier = Modifier.size(20.dp)
                    )
                }
                HorizontalDivider(color = Color(0xFFE5E5EA), thickness = 1.dp)
            }

            // Task 3 - Leak Inspection
            Column(
                modifier = Modifier
                    .padding(bottom = 32.dp, start = 20.dp, end = 20.dp)
                    .fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .padding(bottom = 17.dp, start = 4.dp, end = 4.dp)
                        .fillMaxWidth()
                ) {
                    AsyncImage(
                        model = "https://storage.googleapis.com/tagjs-prod.appspot.com/v1/s6Iu1tVgeK/p4o21tif_expires_30_days.png",
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.padding(end = 16.dp).width(48.dp).height(48.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "Leak Inspection & Fix",
                            color = Color(0xFF181920),
                            fontSize = 14.sp,
                            modifier = Modifier.padding(bottom = 3.dp)
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            AsyncImage(
                                model = "https://storage.googleapis.com/tagjs-prod.appspot.com/v1/s6Iu1tVgeK/5a89quph_expires_30_days.png",
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.padding(end = 4.dp).width(12.dp).height(12.dp)
                            )
                            Text("Tomorrow, 11:45", color = Color(0xFF343642), fontSize = 12.sp, modifier = Modifier.padding(end = 13.dp))
                            AsyncImage(
                                model = "https://storage.googleapis.com/tagjs-prod.appspot.com/v1/s6Iu1tVgeK/3j2mgd2d_expires_30_days.png",
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.padding(end = 3.dp).width(12.dp).height(12.dp)
                            )
                            Text("Paddington, W2", color = Color(0xFF343642), fontSize = 12.sp)
                        }
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = Color(0xFF343642),
                        modifier = Modifier.size(20.dp)
                    )
                }
                HorizontalDivider(color = Color(0xFFE5E5EA), thickness = 1.dp)
            }

            // Earnings cards
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .padding(bottom = 96.dp, start = 20.dp, end = 20.dp)
                    .fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .padding(end = 16.dp)
                        .clip(shape = RoundedCornerShape(12.dp))
                        .weight(1f)
                        .background(color = Color(0xFFF9F9FB), shape = RoundedCornerShape(12.dp))
                        .padding(vertical = 16.dp)
                ) {
                    AsyncImage(
                        model = "https://storage.googleapis.com/tagjs-prod.appspot.com/v1/s6Iu1tVgeK/3k5dmxry_expires_30_days.png",
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .padding(bottom = 8.dp, start = 16.dp)
                            .clip(shape = RoundedCornerShape(12.dp))
                            .width(32.dp).height(32.dp)
                    )
                    Text("Daily Earnings", color = Color(0xFF343642), fontSize = 12.sp, modifier = Modifier.padding(bottom = 4.dp, start = 16.dp))
                    Text("£245.50", color = Color(0xFF181920), fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 16.dp))
                }
                Column(
                    modifier = Modifier
                        .clip(shape = RoundedCornerShape(12.dp))
                        .weight(1f)
                        .background(color = Color(0xFFF9F9FB), shape = RoundedCornerShape(12.dp))
                        .padding(vertical = 20.dp)
                ) {
                    AsyncImage(
                        model = "https://storage.googleapis.com/tagjs-prod.appspot.com/v1/s6Iu1tVgeK/4p9xtxdj_expires_30_days.png",
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .padding(bottom = 16.dp, start = 24.dp)
                            .clip(shape = RoundedCornerShape(12.dp))
                            .width(16.dp).height(16.dp)
                    )
                    Text("Jobs Completed", color = Color(0xFF343642), fontSize = 12.sp, modifier = Modifier.padding(bottom = 4.dp, start = 16.dp))
                    Text("4", color = Color(0xFF181920), fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 16.dp))
                }
            }
        }

        // Fixed bottom navigation bar
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .background(Color(0xFFFFFFFF))
        ) {
            HorizontalDivider(color = Color(0xFFE5E5EA), thickness = 1.dp)
            Row(
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 10.dp)
            ) {
                // Home tab (active)
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.clickable { }
                ) {
                    Icon(
                        imageVector = Icons.Filled.Home,
                        contentDescription = "Home",
                        tint = Color(0xFF00E6BF),
                        modifier = Modifier.size(24.dp)
                    )
                    Text("Home", color = Color(0xFF00E6BF), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }

                // Active tab with badge
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.clickable { }
                ) {
                    BadgedBox(
                        badge = {
                            Badge(
                                containerColor = Color(0xFFDE3B40),
                                contentColor = Color.White
                            ) {
                                Text("9", fontSize = 8.sp)
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.WorkOutline,
                            contentDescription = "Active",
                            tint = Color(0xFF343642),
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Text("Active", color = Color(0xFF343642), fontSize = 10.sp)
                }

                // Profile tab
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.clickable { }
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Person,
                        contentDescription = "Profile",
                        tint = Color(0xFF343642),
                        modifier = Modifier.size(24.dp)
                    )
                    Text("Profile", color = Color(0xFF343642), fontSize = 10.sp)
                }
            }
        }
    }
}